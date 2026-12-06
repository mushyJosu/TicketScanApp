package com.upchiapas.ticketscan.features.scan.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.core.hardware.flash.hasTicketFlash
import com.upchiapas.ticketscan.core.hardware.flash.setTicketFlash
import com.upchiapas.ticketscan.features.scan.domain.ParsedReceipt
import com.upchiapas.ticketscan.features.scan.domain.ScanReceipt
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@HiltViewModel
class ScanViewModel @Inject constructor(private val scanReceipt: ScanReceipt) : ViewModel() {
    val lowLight = scanReceipt.lowLight()
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun startCapture() {
        busy = true
        error = null
    }

    fun failCapture() {
        busy = false
        error = "No se pudo capturar la foto. Intenta de nuevo."
        scanReceipt.acknowledge(false)
    }

    fun recognize(file: File, onReceipt: (ParsedReceipt) -> Unit) {
        viewModelScope.launch {
            try {
                val receipt = scanReceipt(file)
                scanReceipt.acknowledge(receipt != null)
                if (receipt != null) onReceipt(receipt) else error = "No se encontró un total válido en el ticket."
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "No se pudo leer la foto del ticket."
                scanReceipt.acknowledge(false)
            } finally {
                file.delete()
                busy = false
            }
        }
    }
}

@Composable
fun TicketScanner(viewModel: ScanViewModel, onReceipt: (ParsedReceipt) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val lowLight by viewModel.lowLight.collectAsStateWithLifecycle(false)
    var granted by remember { mutableStateOf(false) }
    var requested by remember { mutableStateOf(false) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        requested = true
    }
    LaunchedEffect(Unit) {
        granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (!granted) request.launch(Manifest.permission.CAMERA)
    }
    DisposableEffect(lifecycle, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var torch by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf(false) }
    val capture = remember { ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build() }
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Escanear ticket", style = MaterialTheme.typography.headlineMedium)
        if (!granted) {
            Text("Permite el uso de la cámara para escanear.")
            Button(onClick = { request.launch(Manifest.permission.CAMERA) }) { Text("Solicitar permiso") }
            if (requested) TextButton(onClick = {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName)))
            }) { Text("Abrir ajustes") }
        } else {
            val previewView = remember { PreviewView(context) }
            DisposableEffect(lifecycle, previewView) {
                val future = ProcessCameraProvider.getInstance(context)
                val preview = Preview.Builder().build()
                var released = false
                var provider: ProcessCameraProvider? = null
                future.addListener({
                    if (!released) {
                        try {
                            provider = future.get()
                            preview.surfaceProvider = previewView.surfaceProvider
                            camera = provider?.bindToLifecycle(lifecycle, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture)
                        } catch (_: Exception) {
                            cameraError = true
                        }
                    }
                }, ContextCompat.getMainExecutor(context))
                onDispose {
                    released = true
                    camera?.setTicketFlash(false)
                    provider?.unbind(preview, capture)
                }
            }
            AndroidView(factory = { previewView }, modifier = Modifier.weight(1f).fillMaxWidth())
            if (cameraError) Text("La cámara trasera no está disponible.")
            if (lowLight && camera?.hasTicketFlash() == true && !torch) Text("Hay poca luz. Puedes encender el flash.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = camera != null && !viewModel.busy, onClick = {
                    viewModel.startCapture()
                    val file = try {
                        File.createTempFile("ticket-", ".jpg", context.cacheDir)
                    } catch (_: java.io.IOException) {
                        viewModel.failCapture()
                        return@Button
                    }
                    capture.takePicture(ImageCapture.OutputFileOptions.Builder(file).build(),
                        ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                viewModel.recognize(file, onReceipt)
                            }
                            override fun onError(exception: ImageCaptureException) {
                                file.delete()
                                viewModel.failCapture()
                            }
                        })
                }) { Text(if (viewModel.busy) "Leyendo…" else "Capturar") }
                if (camera?.hasTicketFlash() == true) OutlinedButton(onClick = {
                    torch = !torch
                    camera?.setTicketFlash(torch)
                }) { Text(if (torch) "Apagar flash" else "Encender flash") }
            }
            viewModel.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        TextButton(onClick = onBack, enabled = !viewModel.busy) { Text("Volver") }
    }
}

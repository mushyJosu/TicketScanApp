package com.upchiapas.ticketscan.core.hardware.camera.presentation

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.upchiapas.ticketscan.core.hardware.camera.data.CameraXTicketCapture
import com.upchiapas.ticketscan.core.hardware.camera.domain.TicketCapture
import com.upchiapas.ticketscan.core.hardware.flash.data.CameraXFlashController
import com.upchiapas.ticketscan.core.hardware.flash.domain.FlashController

internal class CameraPreviewState(private val view: PreviewView) {
    var capture by mutableStateOf<TicketCapture?>(null)
        internal set
    var flash by mutableStateOf<FlashController?>(null)
        internal set
    var unavailable by mutableStateOf(false)
        internal set

    @Composable
    fun Surface(modifier: Modifier = Modifier) = AndroidView(factory = { view }, modifier = modifier)
}

@Composable
internal fun rememberCameraPreview(): CameraPreviewState {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val view = remember(context) {
        PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE }
    }
    val state = remember(view, owner) { CameraPreviewState(view) }

    DisposableEffect(state) {
        val future = ProcessCameraProvider.getInstance(context)
        val preview = Preview.Builder().build()
        val capture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY).build()
        var released = false
        var provider: ProcessCameraProvider? = null
        future.addListener({
            if (!released) {
                try {
                    provider = future.get()
                    preview.surfaceProvider = view.surfaceProvider
                    val camera = checkNotNull(provider).bindToLifecycle(
                        owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture,
                    )
                    state.flash = CameraXFlashController(camera)
                    state.capture = CameraXTicketCapture(context, capture)
                } catch (_: Exception) {
                    state.unavailable = true
                }
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            released = true
            state.flash?.setEnabled(false)
            provider?.unbind(preview, capture)
        }
    }
    return state
}

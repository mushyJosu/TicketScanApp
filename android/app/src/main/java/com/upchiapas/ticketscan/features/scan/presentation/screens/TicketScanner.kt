package com.upchiapas.ticketscan.features.scan.presentation.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.ticketscan.core.hardware.camera.presentation.rememberCameraPreview
import com.upchiapas.ticketscan.features.scan.domain.entities.ParsedReceipt
import com.upchiapas.ticketscan.features.scan.presentation.viewmodels.ScanViewModel
import com.upchiapas.ticketscan.ui.theme.*

@Composable
fun TicketScanner(
    viewModel: ScanViewModel,
    onReceipt: (ParsedReceipt) -> Unit,
    onManualEntry: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(enabled = state.busy) {}
    LaunchedEffect(state.receipt, state.busy) {
        if (!state.busy) state.receipt?.let(onReceipt)
    }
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

    if (!granted) {
        TicketPage(top = 62) {
            TicketHeading("Se necesita acceso a la cámara", "Permite usar la cámara para escanear tus tickets.", "CÁMARA")
            if (requested) {
                TicketCard {
                    Text("Acceso no concedido", color = TicketRed, style = MaterialTheme.typography.labelLarge)
                    Text("Sin este permiso no es posible capturar un ticket. Puedes volver a solicitarlo o habilitarlo en los ajustes del dispositivo.",
                        color = TicketMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
            TicketButton(if (requested) "Volver a solicitar permiso" else "Solicitar permiso",
                { request.launch(Manifest.permission.CAMERA) })
            TicketButton("Ingresar gasto manualmente", onManualEntry, secondary = true)
            TextButton(onClick = onBack) { Text("Cancelar") }
            if (requested) TextButton(onClick = {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName)))
            }) { Text("Abrir ajustes") }
        }
        return
    }

    val preview = rememberCameraPreview()
    var torch by remember { mutableStateOf(false) }
    val error = state.error
    when {
        state.busy -> TicketPage {
            TicketHeading("Escanear ticket")
            Spacer(Modifier.height(95.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { TicketSymbol("OCR") }
            Spacer(Modifier.height(10.dp))
            TicketCenteredTitle("Procesando ticket…", "Buscando el monto y la fecha.")
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 30.dp, vertical = 13.dp),
                color = TicketGreen, trackColor = TicketLine)
            Text("La fotografía no se enviará al servidor.", Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                color = TicketMuted, style = MaterialTheme.typography.bodySmall)
        }
        error != null -> TicketPage {
            TicketHeading("Escanear ticket")
            Spacer(Modifier.height(92.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { TicketSymbol("!", error = true) }
            Spacer(Modifier.height(17.dp))
            TicketCenteredTitle(error.title, error.message)
            Spacer(Modifier.height(58.dp))
            TicketButton("Volver a intentar", viewModel::clearError)
            TicketButton("Ingresar gasto manualmente", onManualEntry, secondary = true)
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Regresar al inicio")
            }
        }
        else -> {
            val flash = preview.flash
            val view = LocalView.current
            DisposableEffect(view) {
                val window = (view.context as? android.app.Activity)?.window
                val bars = window?.let { WindowCompat.getInsetsController(it, view) }
                bars?.isAppearanceLightStatusBars = false
                onDispose { bars?.isAppearanceLightStatusBars = true }
            }
            Surface(Modifier.fillMaxSize(), color = TicketDark, contentColor = Color.White) {
                Column(
                    Modifier.systemBarsPadding().padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(32.dp).semantics { contentDescription = "Volver" },
                        ) { Text("‹", fontSize = 26.sp) }
                        Text("Escanear ticket", style = MaterialTheme.typography.headlineSmall)
                    }
                    Text("Centra el ticket dentro del marco.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(22.dp))
                    Box(
                        Modifier.weight(1f, fill = false).heightIn(max = 470.dp).fillMaxWidth().padding(horizontal = 18.dp)
                            .clip(RoundedCornerShape(20.dp)).background(Color(0xFF24433A)),
                        contentAlignment = Alignment.Center,
                    ) {
                        preview.Surface(Modifier.fillMaxSize())
                        Box(Modifier.fillMaxWidth(.64f).fillMaxHeight(.78f)
                            .border(1.dp, Color.White.copy(alpha = .8f), RoundedCornerShape(6.dp)))
                        if (preview.unavailable) Text("La cámara trasera no está disponible.", modifier = Modifier.padding(12.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            Modifier.size(76.dp).clip(CircleShape).background(TicketGreen).border(8.dp, Color.White, CircleShape)
                                .clickable(enabled = preview.capture != null, role = Role.Button, onClickLabel = "Capturar") {
                                    preview.capture?.let(viewModel::capture)
                                }
                                .semantics { contentDescription = "Capturar ticket" },
                        )
                        Text("Capturar", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (flash?.available == true) TextButton(onClick = {
                                if (viewModel.toggleFlash(flash, !torch)) torch = !torch
                            }) { Text(if (torch) "Apagar flash" else "Encender flash", color = TicketMint) }
                            TextButton(onClick = onManualEntry) {
                                Text("Ingresar manualmente", color = TicketMint)
                            }
                        }
                    }
                }
            }
        }
    }
}

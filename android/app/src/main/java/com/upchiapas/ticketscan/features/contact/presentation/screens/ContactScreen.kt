package com.upchiapas.ticketscan.features.contact.presentation.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.ticketscan.BuildConfig
import com.upchiapas.ticketscan.core.ui.components.RequestStatus
import com.upchiapas.ticketscan.core.ui.components.SuccessHeading
import com.upchiapas.ticketscan.features.contact.presentation.viewmodels.ContactViewModel
import com.upchiapas.ticketscan.ui.theme.*

@Composable
fun ContactScreen(vm: ContactViewModel, back: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var intentError by rememberSaveable { mutableStateOf<String?>(null) }
    val hasSupportChannels = listOf(BuildConfig.SUPPORT_EMAIL, BuildConfig.SUPPORT_PHONE, BuildConfig.SUPPORT_WHATSAPP)
        .any { it.isNotBlank() }

    fun open(action: String, uri: String) {
        try {
            context.startActivity(Intent(action, Uri.parse(uri)))
            intentError = null
        } catch (_: ActivityNotFoundException) {
            intentError = "No hay una aplicación para abrir este medio de contacto."
        }
    }

    TicketPage {
        if (state.feedback == "Mensaje enviado.") {
            SuccessHeading("Mensaje recibido", "Tu mensaje quedó registrado en TicketScanApp.")
            TicketButton("Volver", back)
        } else {
            TicketHeading(
                "Contáctame",
                if (hasSupportChannels) "Envía una consulta o elige un medio de contacto." else "Escribe tu consulta.",
                "AYUDA",
            )
            TicketField("Nombre", name, { name = it }, "Tu nombre", !state.busy)
            TicketField("Correo electrónico", email, { email = it }, "correo@ejemplo.com", !state.busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
            TicketField("Mensaje", message, { message = it }, "Escribe tu consulta", !state.busy, singleLine = false)
            TicketButton("Enviar mensaje", { vm.contact(name, email, message) },
                enabled = !state.busy && name.trim().length >= 2 && email.isNotBlank() && message.isNotBlank())
            if (hasSupportChannels) {
                TicketCard {
                    if (BuildConfig.SUPPORT_EMAIL.isNotBlank()) TextButton(onClick = {
                        open(Intent.ACTION_SENDTO, "mailto:" + BuildConfig.SUPPORT_EMAIL)
                    }) { Text("✉  Enviar correo") }
                    if (BuildConfig.SUPPORT_PHONE.isNotBlank()) TextButton(onClick = {
                        open(Intent.ACTION_DIAL, "tel:" + BuildConfig.SUPPORT_PHONE)
                    }) { Text("☎  Llamar") }
                    if (BuildConfig.SUPPORT_WHATSAPP.isNotBlank()) TextButton(onClick = {
                        open(Intent.ACTION_VIEW, "https://wa.me/" + BuildConfig.SUPPORT_WHATSAPP)
                    }) { Text("◉  Abrir WhatsApp") }
                }
            }
            intentError?.let { TicketNotice(it, error = true) }
            TicketButton("Volver", back, secondary = true)
            RequestStatus(state.busy, state.feedback)
        }
    }
}

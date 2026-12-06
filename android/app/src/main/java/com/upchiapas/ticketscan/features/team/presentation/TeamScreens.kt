package com.upchiapas.ticketscan.features.team.presentation

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.YearMonth
import com.upchiapas.ticketscan.BuildConfig
import com.upchiapas.ticketscan.features.expenses.presentation.screens.ExpenseBackground
import com.upchiapas.ticketscan.features.expenses.presentation.screens.ExpenseInk

@Composable
fun ContactScreen(vm: TeamViewModel, back: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var intentError by remember { mutableStateOf<String?>(null) }
    fun open(action: String, uri: String) {
        try {
            context.startActivity(Intent(action, Uri.parse(uri)))
            intentError = null
        } catch (_: ActivityNotFoundException) {
            intentError = "No hay una aplicación para abrir este medio de contacto."
        }
    }
    TeamPage("Contáctame", back) {
        TeamField("Nombre", name, { name = it })
        TeamField("Correo", email, { email = it })
        TeamField("Mensaje", message, { message = it }, singleLine = false)
        Button(onClick = { vm.contact(name, email, message) },
            enabled = !state.busy && name.trim().length >= 2 && email.isNotBlank() && message.isNotBlank()) {
            Text("Enviar mensaje")
        }
        if (BuildConfig.SUPPORT_EMAIL.isNotBlank()) TextButton(onClick = {
            open(Intent.ACTION_SENDTO, "mailto:" + BuildConfig.SUPPORT_EMAIL)
        }) { Text("Correo") }
        if (BuildConfig.SUPPORT_PHONE.isNotBlank()) TextButton(onClick = {
            open(Intent.ACTION_DIAL, "tel:" + BuildConfig.SUPPORT_PHONE)
        }) { Text("Teléfono") }
        if (BuildConfig.SUPPORT_WHATSAPP.isNotBlank()) TextButton(onClick = {
            open(Intent.ACTION_VIEW, "https://wa.me/" + BuildConfig.SUPPORT_WHATSAPP)
        }) { Text("WhatsApp") }
        intentError?.let { Text(it) }
        Status(state)
    }
}

@Composable
fun LinksScreen(vm: TeamViewModel, accountant: Boolean, back: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    LaunchedEffect(accountant) { vm.refresh(accountant) }
    TeamPage(if (accountant) "Clientes vinculados" else "Vínculos e invitaciones", back) {
        if (accountant) {
            TeamField("Correo del cliente", email, { email = it })
            Button(onClick = { vm.invite(email) }, enabled = !state.busy && email.isNotBlank()) {
                Text("Enviar invitación")
            }
            if (!state.busy && state.linked.isEmpty()) Text("Todavía no hay clientes vinculados.")
            state.linked.forEach { client ->
                OutlinedButton(onClick = { vm.select(client) }, enabled = !state.busy) { Text(client.name) }
            }
            state.selected?.let { client ->
                Text(client.name, style = MaterialTheme.typography.titleMedium)
                Row {
                    TextButton(onClick = { vm.changeMonth(state.month.minusMonths(1)) }, enabled = !state.busy && state.month > YearMonth.of(1, 1)) { Text("‹") }
                    Text(state.month.toString(), modifier = Modifier.padding(top = 14.dp))
                    TextButton(onClick = { vm.changeMonth(state.month.plusMonths(1)) }, enabled = !state.busy && state.month < YearMonth.of(9999, 12)) { Text("›") }
                }
                state.summary?.let { summary ->
                    Text("Total: MXN " + summary.total.toPlainString())
                    summary.latest.forEach { expense ->
                        Text(expense.expenseDate + " · MXN " + expense.amount.toPlainString())
                    }
                    if (summary.reviewed) Text("Mes revisado")
                    else Button(onClick = vm::review, enabled = !state.busy) { Text("Marcar como revisado") }
                }
                if (!state.busy && state.summary == null) TextButton(onClick = { vm.select(client) }) { Text("Reintentar resumen") }
            }
        } else {
            if (!state.busy && state.invitations.isEmpty()) Text("No hay invitaciones pendientes.")
            state.invitations.forEach { invitation ->
                Text(invitation.name + " · " + invitation.email)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { vm.respond(invitation.id, true) }, enabled = !state.busy) { Text("Aceptar") }
                    OutlinedButton(onClick = { vm.respond(invitation.id, false) }, enabled = !state.busy) { Text("Rechazar") }
                }
            }
            state.linked.forEach { linked ->
                Text(linked.name + " · " + linked.email)
                TextButton(onClick = { vm.revoke(linked.id) }, enabled = !state.busy) { Text("Revocar vínculo") }
            }
        }
        Status(state)
        TextButton(onClick = { vm.refresh(accountant) }, enabled = !state.busy) { Text("Actualizar") }
    }
}

@Composable
private fun TeamField(label: String, value: String, change: (String) -> Unit, singleLine: Boolean = true) {
    OutlinedTextField(value, change, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = singleLine)
}

@Composable
private fun Status(state: TeamUiState) {
    if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    state.feedback?.let { Text(it) }
}

@Composable
private fun TeamPage(title: String, back: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxSize(), color = ExpenseBackground, contentColor = ExpenseInk) {
        Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            content()
            TextButton(onClick = back) { Text("Volver") }
        }
    }
}

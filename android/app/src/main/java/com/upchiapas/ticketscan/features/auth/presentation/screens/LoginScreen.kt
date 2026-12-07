package com.upchiapas.ticketscan.features.auth.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginUiState
import com.upchiapas.ticketscan.ui.theme.*

@Composable
fun LoginScreen(
    state: LoginUiState,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit,
    clearFeedback: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    if (state.error == "Tu sesión expiró. Vuelve a iniciar sesión.") {
        TicketPage(top = 66) {
            TicketBrand()
            Spacer(Modifier.height(78.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { TicketSymbol("!") }
            Spacer(Modifier.height(18.dp))
            TicketCenteredTitle("Sesión expirada", "Inicia sesión nuevamente para acceder a tus gastos.")
            Spacer(Modifier.height(78.dp))
            TicketButton("Volver a iniciar sesión", clearFeedback)
        }
        return
    }

    TicketPage(spacing = 0, top = 45, bottomBar = {
        Box(Modifier.fillMaxWidth().padding(bottom = 20.dp), contentAlignment = Alignment.Center) {
            Text("Tus datos permanecen protegidos.", style = MaterialTheme.typography.bodySmall, color = TicketMuted)
        }
    }) {
        TicketBrand()
        Spacer(Modifier.height(55.dp))
        TicketHeading("Bienvenido de nuevo", "Tus gastos, en un solo lugar.")
        Spacer(Modifier.height(62.dp))
        state.notice?.let {
            TicketNotice(it)
            Spacer(Modifier.height(12.dp))
        }
        AuthField("Correo electrónico", email, { email = it }, state.loading, KeyboardType.Email, "correo@ejemplo.com")
        Spacer(Modifier.height(22.dp))
        AuthField("Contraseña", password, { password = it }, state.loading, KeyboardType.Password, "••••••••")
        Spacer(Modifier.height(35.dp))
        TicketButton(if (state.loading) "Iniciando sesión…" else "Iniciar sesión", {
            onLogin(email, password)
            password = ""
        }, enabled = !state.loading)
        AuthFeedback(state)
        Spacer(Modifier.height(15.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("¿No tienes una cuenta?", color = TicketMuted, style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onRegister, enabled = !state.loading) {
                Text("Regístrate", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProfileScreen(
    title: String,
    profile: UserProfile,
    state: LoginUiState,
    onLogout: () -> Unit,
    onLinks: (() -> Unit)? = null,
    onContact: (() -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
) {
    val accountant = profile.role == UserRole.CONTADOR
    TicketPage(spacing = if (accountant) 14 else 27, top = 15, bottomBar = bottomBar) {
        TicketHeading(title, if (accountant) "Administra tu sesión de Contador." else "Administra tu sesión", if (accountant) "CUENTA" else null)
        val identity: @Composable () -> Unit = {
            Text(profile.name, style = MaterialTheme.typography.titleLarge)
            Text(
                if (accountant) "Rol: Contador · Sesión activa" else "Rol: Cliente · Sesión activa",
                color = TicketGreen, style = MaterialTheme.typography.labelSmall,
            )
        }
        if (accountant) {
            TicketCard {
                Text(profile.name.take(1).uppercase(), style = MaterialTheme.typography.titleLarge, color = TicketGreen)
                identity()
            }
        } else {
            TicketCard(Modifier.fillMaxWidth().padding(top = 10.dp).heightIn(min = 150.dp)) {
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TicketSymbol(profile.name.take(1).uppercase(), size = 64)
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) { identity() }
                }
            }
        }
        TicketButton("Cerrar sesión", onLogout, modifier = Modifier.fillMaxWidth().padding(top = if (accountant) 0.dp else 12.dp),
            enabled = !state.loading, destructive = true)
        if (onLinks != null) TicketButton("Vínculo con contador", onLinks, secondary = true)
        if (onContact != null) TicketButton("Contáctame", onContact, secondary = true)
        AuthFeedback(state)
    }
}

@Composable
internal fun AuthPage(content: @Composable ColumnScope.() -> Unit) = TicketPage(content = content)

@Composable
internal fun AuthField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    loading: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    hint: String = "",
) {
    TicketField(
        label, value, onChange, hint = hint, enabled = !loading,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (keyboardType == KeyboardType.Password) PasswordVisualTransformation() else VisualTransformation.None,
    )
}

@Composable
internal fun AuthFeedback(state: LoginUiState) {
    if (state.loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
    state.error?.let {
        Spacer(Modifier.height(10.dp))
        TicketNotice(it, error = true)
    }
}

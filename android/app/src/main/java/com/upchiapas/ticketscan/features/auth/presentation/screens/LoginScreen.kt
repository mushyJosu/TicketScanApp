package com.upchiapas.ticketscan.features.auth.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginUiState

@Composable
fun LoginScreen(state: LoginUiState, onLogin: (String, String) -> Unit, onRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthPage {
        Text("TicketScanApp", style = MaterialTheme.typography.headlineMedium)
        state.notice?.let { Text(it) }
        AuthField("Correo", email, { email = it }, state.loading, KeyboardType.Email)
        AuthField("Contraseña", password, { password = it }, state.loading, KeyboardType.Password)
        Button(
            onClick = {
                onLogin(email, password)
                password = ""
            },
            enabled = !state.loading,
        ) { Text("Iniciar sesión") }
        TextButton(onClick = onRegister, enabled = !state.loading) { Text("Crear cuenta") }
        AuthFeedback(state)
    }
}

@Composable
fun ProfileScreen(title: String, profile: UserProfile, state: LoginUiState, onLogout: () -> Unit) {
    AuthPage {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(profile.name, style = MaterialTheme.typography.titleLarge)
        Button(onClick = onLogout, enabled = !state.loading) { Text("Cerrar sesión") }
        AuthFeedback(state)
    }
}

@Composable
internal fun AuthPage(content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

@Composable
internal fun AuthField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    loading: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (keyboardType == KeyboardType.Password) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        singleLine = true,
        enabled = !loading,
    )
}

@Composable
internal fun AuthFeedback(state: LoginUiState) {
    if (state.loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

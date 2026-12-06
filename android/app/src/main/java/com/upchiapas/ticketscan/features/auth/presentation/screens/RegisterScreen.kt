package com.upchiapas.ticketscan.features.auth.presentation.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginUiState

@Composable
fun RegisterScreen(
    state: LoginUiState,
    onRegister: (String, String, String, UserRole?) -> Unit,
    onBack: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf<UserRole?>(null) }

    AuthPage {
        Text("Crear cuenta", style = MaterialTheme.typography.headlineMedium)
        AuthField("Nombre", name, { name = it }, state.loading)
        AuthField("Correo", email, { email = it }, state.loading, KeyboardType.Email)
        AuthField("Contraseña", password, { password = it }, state.loading, KeyboardType.Password)
        Text("Tipo de cuenta")
        Row(Modifier.selectableGroup()) {
            UserRole.entries.forEach { option ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.selectable(
                        selected = role == option,
                        enabled = !state.loading,
                        role = Role.RadioButton,
                        onClick = { role = option },
                    ).padding(8.dp),
                ) {
                    RadioButton(selected = role == option, onClick = null, enabled = !state.loading)
                    Text(if (option == UserRole.CLIENTE) "Cliente" else "Contador")
                }
            }
        }
        Button(onClick = { onRegister(name, email, password, role) }, enabled = !state.loading) {
            Text("Registrar")
        }
        TextButton(onClick = onBack, enabled = !state.loading) { Text("Volver al inicio") }
        AuthFeedback(state)
    }
}

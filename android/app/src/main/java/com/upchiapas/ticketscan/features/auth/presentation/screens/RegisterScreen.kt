package com.upchiapas.ticketscan.features.auth.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginUiState
import com.upchiapas.ticketscan.ui.theme.*

@Composable
fun RegisterScreen(
    state: LoginUiState,
    onRegister: (String, String, String, UserRole?) -> Unit,
    onBack: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf(UserRole.CLIENTE) }

    TicketPage(top = 34, spacing = 19) {
        TicketBrand()
        Spacer(Modifier.height(18.dp))
        TicketHeading("Crea tu cuenta", "Selecciona tu rol y completa tus datos.")
        Spacer(Modifier.height(19.dp))
        AuthField("Nombre", name, { name = it }, state.loading, hint = "Tu nombre")
        AuthField("Correo electrónico", email, { email = it }, state.loading, KeyboardType.Email, "correo@ejemplo.com")
        AuthField("Contraseña", password, { password = it }, state.loading, KeyboardType.Password, "Crea una contraseña")
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Tipo de cuenta", style = MaterialTheme.typography.labelMedium)
            Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                UserRole.entries.forEach { option ->
                    val selected = role == option
                    val shape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            .background(if (selected) TicketGreen else TicketMint, shape)
                            .border(1.dp, TicketGreen, shape)
                            .selectable(selected, enabled = !state.loading, role = Role.RadioButton) { role = option },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (option == UserRole.CLIENTE) "Cliente" else "Contador",
                            color = if (selected) Color.White else TicketInk, style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
            Text("Si eliges Contador, al registrarte entrarás a tu lista de Clientes.", color = TicketMuted,
                style = MaterialTheme.typography.bodySmall)
        }
        TicketButton("Crear cuenta", { onRegister(name, email, password, role) }, enabled = !state.loading)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextButton(onClick = onBack, enabled = !state.loading) { Text("¿Ya tienes cuenta? Inicia sesión") }
        }
        AuthFeedback(state)
    }
}

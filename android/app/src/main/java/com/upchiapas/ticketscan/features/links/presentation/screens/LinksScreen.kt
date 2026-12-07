package com.upchiapas.ticketscan.features.links.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.ticketscan.core.ui.components.PersonCard
import com.upchiapas.ticketscan.core.ui.components.RequestStatus
import com.upchiapas.ticketscan.core.ui.components.SuccessHeading
import com.upchiapas.ticketscan.features.links.presentation.viewmodels.LinksViewModel
import com.upchiapas.ticketscan.ui.theme.*

@Composable
fun LinksScreen(vm: LinksViewModel, back: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    var revokeId by rememberSaveable { mutableStateOf<Int?>(null) }
    var rejectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    var rejectedName by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { vm.refresh(false) }

    val link = state.linked.firstOrNull { it.id == revokeId }
    val rejected = rejectedName?.takeIf { !state.busy && state.feedback == null && state.invitations.none { it.id == rejectedId } }
    BackHandler(enabled = link != null) { revokeId = null }
    TicketPage {
        when {
            link != null -> {
                TicketHeading("Vínculo con contador", "Administra quién puede consultar tus resúmenes.", "MI CONTADOR")
                PersonCard(link.name, link.email, trailing = "Vínculo activo")
                TicketCard {
                    Text("¿Dejar de compartir tus resúmenes?", style = MaterialTheme.typography.labelLarge)
                    Text("Al revocar, este Contador dejará de consultar tus periodos.", color = TicketMuted)
                }
                TicketButton("Revocar vínculo", { vm.revoke(link.id) }, destructive = true, enabled = !state.busy)
                TicketButton("Conservar vínculo", { revokeId = null }, secondary = true)
            }
            rejected != null -> {
                SuccessHeading("Invitación rechazada", "Has rechazado la invitación de $rejected.")
                TicketCard {
                    Text("SIN VÍNCULO ACTIVO", style = MaterialTheme.typography.labelSmall, color = TicketMuted)
                    Text("No se compartirá tu resumen de gastos con este Contador.", color = TicketMuted)
                }
                TicketButton("Volver al inicio", back)
            }
            else -> {
                val hasInvitation = state.invitations.isNotEmpty()
                TicketHeading(if (hasInvitation) "Tienes una invitación" else "Vínculo con contador",
                    if (hasInvitation) "Un Contador quiere vincular su cuenta contigo." else "Administra quién puede consultar tus resúmenes.",
                    "VINCULACIÓN")
                if (!state.busy && !hasInvitation && state.linked.isEmpty()) {
                    TicketCard { Text("No hay invitaciones pendientes.", color = TicketMuted) }
                }
                state.invitations.forEach { invitation ->
                    PersonCard(invitation.name, invitation.email, label = "CONTADOR QUE INVITA") {
                        Text("El Contador podrá consultar tus resúmenes mensuales cuando aceptes el vínculo.", color = TicketMuted,
                            style = MaterialTheme.typography.bodySmall)
                    }
                    TicketButton("Aceptar invitación", { vm.respond(invitation.id, true) }, enabled = !state.busy)
                    TicketButton("Rechazar", {
                        rejectedId = invitation.id
                        rejectedName = invitation.name
                        vm.respond(invitation.id, false)
                    }, enabled = !state.busy, destructive = true)
                }
                state.linked.forEach { linked ->
                    PersonCard(linked.name, linked.email, trailing = "Vínculo activo") {
                        TicketButton("Administrar vínculo", { revokeId = linked.id }, secondary = true)
                    }
                }
                TextButton(onClick = { vm.refresh(false) }, enabled = !state.busy) { Text("Actualizar") }
                TicketButton("Volver", back, secondary = true)
            }
        }
        RequestStatus(state.busy, state.feedback)
    }
}

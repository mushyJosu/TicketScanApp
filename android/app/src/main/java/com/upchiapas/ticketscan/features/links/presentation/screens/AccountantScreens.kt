package com.upchiapas.ticketscan.features.links.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.ticketscan.core.ui.components.PersonCard
import com.upchiapas.ticketscan.core.ui.components.RequestStatus
import com.upchiapas.ticketscan.core.ui.components.SuccessHeading
import com.upchiapas.ticketscan.features.links.presentation.viewmodels.LinksViewModel
import com.upchiapas.ticketscan.features.review.presentation.screens.ReviewScreen
import com.upchiapas.ticketscan.features.review.presentation.viewmodels.ReviewViewModel
import com.upchiapas.ticketscan.ui.theme.*

@Composable
internal fun AccountantScreens(
    vm: LinksViewModel,
    review: ReviewViewModel,
    startInReviews: Boolean = false,
    onAccount: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val reviewState by review.state.collectAsStateWithLifecycle()
    var inReviews by rememberSaveable { mutableStateOf(startInReviews) }
    var page by rememberSaveable { mutableStateOf("clients") }
    var email by rememberSaveable { mutableStateOf("") }
    var waitingForReview by rememberSaveable { mutableStateOf(false) }
    val goToList: () -> Unit = {
        page = "clients"
        vm.refresh(true)
    }

    LaunchedEffect(Unit) { vm.refresh(true) }
    LaunchedEffect(reviewState.feedback, waitingForReview) {
        if (waitingForReview && reviewState.feedback == "Mes marcado como revisado.") {
            waitingForReview = false
            page = "reviewed"
        }
    }
    BackHandler(enabled = page != "clients") {
        when (page) {
            "confirm", "reviewed" -> page = "summary"
            else -> goToList()
        }
    }

    val tabs: @Composable () -> Unit = {
        val active = if (inReviews) TicketTab.REVIEWS else TicketTab.CLIENTS
        TicketNavigation(active) { tab ->
            when (tab) {
                TicketTab.CLIENTS -> { inReviews = false; goToList() }
                TicketTab.REVIEWS -> { inReviews = true; goToList() }
                TicketTab.ACCOUNTANT_PROFILE -> onAccount()
                else -> Unit
            }
        }
    }
    TicketPage(top = 17, bottomBar = if (page == "confirm" || page == "summary") null else tabs) {
        when (page) {
            "invite" -> {
                if (state.feedback == "Invitación enviada.") {
                    SuccessHeading("Invitación enviada", "La invitación fue enviada correctamente.")
                    TicketCard {
                        Text("EN ESPERA DE RESPUESTA", color = TicketMuted, style = MaterialTheme.typography.labelSmall)
                        Text(email, style = MaterialTheme.typography.titleLarge)
                        Text("El Cliente podrá aceptar o rechazar el vínculo.", color = TicketMuted)
                        Text("●  Pendiente", style = MaterialTheme.typography.labelMedium, color = TicketGreen)
                    }
                    TicketButton("Volver a Mis clientes", goToList)
                    TicketButton("Invitar a otro cliente", { email = ""; vm.refresh(true) }, secondary = true)
                } else {
                    TicketHeading("Invitar cliente", "Envía una invitación para vincular una cuenta de Cliente.", "CLIENTES")
                    TicketCard {
                        Text("Invitación por correo", style = MaterialTheme.typography.labelLarge)
                        Text("El Cliente recibirá una invitación y podrá aceptar o rechazar.", color = TicketMuted)
                    }
                    TicketField("Correo electrónico", email, { email = it }, "cliente@ejemplo.com", !state.busy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                    Text("El vínculo solo se activa cuando el Cliente acepta la invitación.", color = TicketMuted,
                        style = MaterialTheme.typography.bodySmall)
                    if (state.feedback == "No se encontró el recurso solicitado.") {
                        TicketNotice("No encontramos un Cliente con este correo.", error = true)
                    } else {
                        RequestStatus(state.busy, state.feedback)
                    }
                    TicketButton("Enviar invitación", { vm.invite(email) }, enabled = !state.busy && email.isNotBlank())
                    TicketButton("Cancelar", goToList, secondary = true)
                }
            }
            "summary", "confirm", "reviewed" -> ReviewScreen(
                reviewState,
                page,
                onPage = { page = it },
                onReview = {
                    waitingForReview = true
                    review.review()
                },
                onMonth = review::changeMonth,
                onRetry = review::select,
                onBack = goToList,
            )
            else -> {
                when {
                    state.busy && state.linked.isEmpty() -> {
                        TicketHeading("Cargando clientes…", "Estamos consultando tus vínculos.", "MIS CLIENTES")
                        TicketCard {
                            Column(Modifier.fillMaxWidth().padding(vertical = 36.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                CircularProgressIndicator(Modifier.size(26.dp))
                                Text("Obteniendo información", color = TicketMuted)
                            }
                        }
                    }
                    state.feedback != null && state.linked.isEmpty() -> {
                        TicketHeading("No pudimos cargar tus clientes", "Comprueba tu conexión e inténtalo de nuevo.", "MIS CLIENTES")
                        TicketNotice(state.feedback.orEmpty(), error = true)
                        TicketButton("Reintentar", { vm.refresh(true) })
                    }
                    state.linked.isEmpty() -> {
                        TicketHeading("Aún no tienes clientes", "Aquí verás los Clientes que acepten tu invitación.", "MIS CLIENTES")
                        TicketCard {
                            Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) { TicketSymbol("+", size = 52) }
                            TicketCenteredTitle("Comienza invitando a un Cliente", "Envía una invitación por correo para iniciar un vínculo.")
                        }
                        TicketButton("Invitar cliente", { page = "invite" })
                    }
                    else -> {
                        TicketHeading(if (inReviews) "Revisiones" else "Mis clientes",
                            "Administra tus vínculos y revisiones mensuales.", "PANEL DEL CONTADOR")
                        TicketCard {
                            Text("CLIENTES VINCULADOS", color = TicketMuted, style = MaterialTheme.typography.labelSmall)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(state.linked.size.toString(), style = MaterialTheme.typography.headlineMedium)
                                Text("Vínculos activos", color = TicketMuted)
                            }
                            Text("Consulta sus gastos y revisa cada periodo.", color = TicketMuted)
                        }
                        state.linked.forEach { client ->
                            PersonCard(client.name, client.email, trailing = "Activo") {
                                TicketButton("Ver resumen", {
                                    review.select(client)
                                    page = "summary"
                                }, secondary = true, enabled = !state.busy)
                            }
                        }
                        TicketButton("Invitar cliente", { page = "invite" }, enabled = !state.busy)
                        TextButton(onClick = { vm.refresh(true) }, enabled = !state.busy) { Text("Actualizar") }
                    }
                }
            }
        }
    }
}

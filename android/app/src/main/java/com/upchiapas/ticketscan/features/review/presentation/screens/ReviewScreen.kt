package com.upchiapas.ticketscan.features.review.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.ticketscan.core.ui.components.PersonCard
import com.upchiapas.ticketscan.core.ui.components.RequestStatus
import com.upchiapas.ticketscan.core.ui.components.SuccessHeading
import com.upchiapas.ticketscan.features.expenses.presentation.screens.MonthPicker
import com.upchiapas.ticketscan.features.expenses.presentation.screens.asCurrency
import com.upchiapas.ticketscan.features.expenses.presentation.screens.displayMonth
import com.upchiapas.ticketscan.features.links.domain.entities.LinkPerson
import com.upchiapas.ticketscan.features.review.presentation.viewmodels.ReviewUiState
import com.upchiapas.ticketscan.ui.theme.*
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

@Composable
internal fun ReviewScreen(
    state: ReviewUiState,
    page: String,
    onPage: (String) -> Unit,
    onReview: () -> Unit,
    onMonth: (YearMonth) -> Unit,
    onRetry: (LinkPerson) -> Unit,
    onBack: () -> Unit,
) {
        val client = state.selected
        if (client == null) {
            TicketHeading("Resumen mensual", "Elige uno de tus clientes para consultar sus gastos.", "CLIENTE")
            TicketButton("Volver a Mis clientes", onBack)
        } else when (page) {
            "summary" -> {
                TicketHeading(client.name, "Resumen de gastos", "CLIENTE")
                Surface(Modifier.fillMaxWidth(), color = androidx.compose.ui.graphics.Color.White,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                    MonthPicker(state.month, onMonth, TicketInk, Modifier.padding(horizontal = 16.dp), centered = true)
                }
                state.summary?.let { summary ->
                    TicketCard(color = TicketDark) {
                        Text("GASTO TOTAL DEL MES", color = androidx.compose.ui.graphics.Color.White,
                            style = MaterialTheme.typography.labelSmall)
                        Text(summary.total.asCurrency(), color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold,
                            fontSize = 33.sp, lineHeight = 40.sp)
                        Text("Resumen del periodo seleccionado", color = TicketMint, style = MaterialTheme.typography.bodySmall)
                    }
                    if (summary.byCategory.isNotEmpty()) TicketCard {
                        summary.byCategory.sortedBy { it.category.ordinal }.forEach { category ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(category.category.label)
                                val share = if (summary.total.signum() > 0) category.total.multiply(BigDecimal(100))
                                    .divide(summary.total, 0, RoundingMode.HALF_UP).toPlainString() else "0"
                                Text("${category.total.asCurrency()} · $share%", color = TicketMuted)
                            }
                        }
                    }
                    Text("Últimos tickets", style = MaterialTheme.typography.titleLarge)
                    summary.latest.forEach { expense ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(expense.description ?: expense.category.label, Modifier.weight(1f))
                            Text(expense.amount.asCurrency(), fontWeight = FontWeight.Bold)
                        }
                    }
                    if (summary.reviewed) TicketNotice("Mes revisado")
                    else TicketButton("Marcar mes como revisado", { onPage("confirm") }, enabled = !state.busy)
                }
                if (!state.busy && state.summary == null) TicketButton("Reintentar resumen", { onRetry(client) }, secondary = true)
                RequestStatus(state.busy, state.feedback?.takeUnless { it == "Mes marcado como revisado." })
                TicketButton("Volver a Mis clientes", onBack, secondary = true)
            }
            "confirm" -> {
                TicketHeading("¿Marcar ${state.month.displayMonth()} como revisado?",
                    "Confirma cuando hayas terminado de revisar el resumen de ${client.name}.", "REVISIÓN MENSUAL")
                PersonCard(client.name, client.email, label = "CLIENTE") { Text(state.month.displayMonth(), fontWeight = FontWeight.Bold) }
                TicketButton("Confirmar revisión", onReview, enabled = !state.busy)
                TicketButton("Volver al resumen", { onPage("summary") }, secondary = true, enabled = !state.busy)
                RequestStatus(state.busy, state.feedback?.takeUnless { it == "Mes marcado como revisado." })
            }
            else -> {
                SuccessHeading("Mes marcado como revisado", "La revisión de ${state.month.displayMonth()} se registró correctamente.")
                PersonCard(client.name, client.email, label = "CLIENTE") { Text(state.month.displayMonth(), color = TicketMuted) }
                TicketButton("Volver a Mis clientes", onBack)
                TicketButton("Ver resumen del cliente", { onPage("summary") }, secondary = true)
            }
        }
}

package com.upchiapas.ticketscan.features.expenses.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.ticketscan.features.expenses.domain.entities.Expense
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseCategory
import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.DashboardUiState
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.ExpenseHistoryUiState
import com.upchiapas.ticketscan.ui.theme.*
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private val Mexico = Locale.forLanguageTag("es-MX")
private val MonthFormat = DateTimeFormatter.ofPattern("MMMM uuuu", Mexico)
private val ShortDate = DateTimeFormatter.ofPattern("d MMM", Mexico)

@Composable
internal fun DashboardScreen(
    name: String,
    state: DashboardUiState,
    onMonth: (YearMonth) -> Unit,
    onRefresh: () -> Unit,
    onRegister: () -> Unit,
    onHistory: () -> Unit,
    onExpense: (Expense) -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    TicketPage(spacing = 10, top = 14, bottomBar = bottomBar) {
        TicketHeading("Hola, $name", "Tu resumen de gastos")
        if (!state.offline) Spacer(Modifier.height(2.dp))
        if (state.offline) {
            TicketCard(color = Color(0xFFFFF3D9)) {
                Text(
                    if (state.summary == null) "Sin conexión" else "Sin conexión · Mostrando datos guardados",
                    style = MaterialTheme.typography.labelMedium, color = Color(0xFF8B641C),
                )
            }
        }
        SummaryCard(state.month, state.summary, state.offline, onMonth)
        ExpenseStatus(state, onRefresh)
        val summary = state.summary
        if (summary != null && summary.byCategory.isNotEmpty()) {
            if (state.offline) {
                TicketCard {
                    summary.byCategory.forEach { Text("${it.category.label} · ${it.total.asCurrency()}") }
                }
            } else {
                Spacer(Modifier.height(4.dp))
                CategoryBreakdown(summary)
            }
        }
        if (summary != null) {
            if (summary.latest.isEmpty()) Text("Todavía no hay gastos en este mes.", color = TicketMuted)
            else {
                Spacer(Modifier.height(4.dp))
                val recent = summary.latest.take(2)
                Text(
                    if (recent.size == 1) "Gasto más reciente" else "Dos gastos más recientes",
                    style = MaterialTheme.typography.titleLarge,
                )
                recent.forEach { expense -> ExpenseRow(expense) { onExpense(expense) } }
                TextButton(onClick = onHistory, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Ver historial completo")
                }
            }
        }
        TicketButton("Registrar gasto", onRegister, secondary = true)
    }
}

@Composable
internal fun ExpenseHistory(
    month: YearMonth,
    history: ExpenseHistoryUiState,
    recentCached: List<Expense>,
    onMonth: (YearMonth) -> Unit,
    onRefresh: () -> Unit,
    onExpense: (Expense) -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    val expenses = history.expenses ?: recentCached
    TicketPage(spacing = 9, top = 20, bottomBar = bottomBar) {
        TicketHeading("Historial")
        Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            MonthPicker(month, onMonth, TicketInk, Modifier.padding(horizontal = 15.dp), centered = true)
        }
        if (history.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        history.error?.let {
            TicketNotice(it, error = true)
            TicketButton("Reintentar", onRefresh, secondary = true)
        }
        if (history.expenses != null) {
            Text("Todos los gastos del mes", style = MaterialTheme.typography.titleLarge)
            if (expenses.isEmpty()) Text("Todavía no hay gastos en este mes.", color = TicketMuted)
        } else if (expenses.isNotEmpty()) {
            Text("Gastos recientes guardados", style = MaterialTheme.typography.titleLarge)
        }
        expenses.forEach { expense -> ExpenseRow(expense) { onExpense(expense) } }
    }
}

@Composable
internal fun ExpenseDetails(
    expense: Expense,
    deleting: Boolean,
    deleteError: String?,
    onDelete: () -> Unit,
    onClearDeleteError: () -> Unit,
    onBack: () -> Unit,
) {
    var confirming by rememberSaveable(expense.id) { mutableStateOf(false) }
    val name = expense.description?.takeIf { it.isNotBlank() } ?: expense.category.label
    val dismissConfirmation: () -> Unit = {
        if (!deleting) {
            confirming = false
            onClearDeleteError()
        }
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = dismissConfirmation,
            title = { Text("¿Eliminar este gasto?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("$name · ${expense.amount.asCurrency()}", fontWeight = FontWeight.Bold)
                    Text("Se borrará de tu historial y dejará de contar en el resumen mensual que consulta tu contador vinculado.")
                    Text("Esta acción no se puede deshacer.")
                    deleteError?.let { TicketNotice(it, error = true) }
                }
            },
            confirmButton = {
                TextButton(onClick = onDelete, enabled = !deleting) {
                    Text(if (deleting) "Eliminando…" else "Sí, eliminar", color = TicketRed)
                }
            },
            dismissButton = {
                TextButton(onClick = dismissConfirmation, enabled = !deleting) { Text("Cancelar") }
            },
        )
    }
    TicketPage(spacing = 24, top = 20) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(36.dp).semantics { contentDescription = "Volver" }) {
                Text("‹", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            TicketHeading("Detalle del gasto")
        }
        Surface(Modifier.fillMaxWidth(), color = TicketDark, contentColor = Color.White, shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(name, style = MaterialTheme.typography.titleLarge)
                Text(expense.amount.asCurrency(), fontWeight = FontWeight.Bold, fontSize = 38.sp, lineHeight = 46.sp)
                Text("Gasto registrado", style = MaterialTheme.typography.bodySmall)
            }
        }
        TicketCard {
            Text("Comercio: $name", fontWeight = FontWeight.Bold)
            val date = runCatching { LocalDate.parse(expense.expenseDate).format(DateTimeFormatter.ofPattern("dd/MM/uuuu")) }
                .getOrDefault(expense.expenseDate)
            Text("Fecha: $date")
            Text("Categoría: ${expense.category.label}")
        }
        TicketButton("Eliminar gasto", { confirming = true }, enabled = !deleting, destructive = true)
        TicketButton("Volver al historial", onBack, enabled = !deleting, secondary = true)
    }
}

@Composable
private fun ExpenseStatus(state: DashboardUiState, onRefresh: () -> Unit) {
    if (state.refreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
    (state.error ?: state.cacheError)?.let {
        if (!state.offline || state.summary == null) TicketNotice(it, error = true)
        TicketButton("Reintentar", onRefresh, secondary = true)
    }
}

@Composable
internal fun MonthPicker(
    month: YearMonth,
    onMonth: (YearMonth) -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
) {
    Row(
        if (centered) modifier.fillMaxWidth() else modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
    ) {
        if (!centered) Text(
            month.displayMonth(), fontWeight = FontWeight.Bold, color = color, style = MaterialTheme.typography.bodyMedium,
        )
        IconButton(
            onClick = { onMonth(month.minusMonths(1)) },
            enabled = month > YearMonth.of(1, 1),
            modifier = Modifier.size(40.dp).semantics { contentDescription = "Mes anterior" },
        ) { Text("‹", color = color, fontWeight = FontWeight.Bold) }
        if (centered) Text(
            month.displayMonth(), fontWeight = FontWeight.Bold, color = color, style = MaterialTheme.typography.bodyMedium,
        )
        IconButton(
            onClick = { onMonth(month.plusMonths(1)) },
            enabled = month < YearMonth.of(9999, 12),
            modifier = Modifier.size(40.dp).semantics { contentDescription = "Mes siguiente" },
        ) { Text("›", color = color, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun SummaryCard(month: YearMonth, summary: MonthlySummary?, offline: Boolean, onMonth: (YearMonth) -> Unit) {
    val color = if (offline) TicketInk else Color.White
    Surface(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        color = if (offline) Color.White else TicketDark, contentColor = color,
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            MonthPicker(month, onMonth, color)
            Spacer(Modifier.height(9.dp))
            Text("Gasto total del mes", style = MaterialTheme.typography.bodyMedium)
            Text(
                summary?.total?.asCurrency() ?: "—", fontSize = 36.sp, lineHeight = 46.sp, fontWeight = FontWeight.Bold,
            )
            summary?.let {
                Spacer(Modifier.height(7.dp))
                Text(
                    if (offline) "Datos guardados en este dispositivo" else comparison(it),
                    style = MaterialTheme.typography.bodySmall,
                )
                if (it.reviewed) Text("Mes revisado por tu contador", style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun comparison(summary: MonthlySummary): String {
    if (summary.previousMonthTotal.signum() <= 0) return "Mes anterior: ${summary.previousMonthTotal.asCurrency()}"
    val delta = summary.total.subtract(summary.previousMonthTotal).multiply(BigDecimal(100))
        .divide(summary.previousMonthTotal, 0, RoundingMode.HALF_UP).toInt()
    return when {
        delta < 0 -> "${-delta}% menos que el mes anterior"
        delta > 0 -> "$delta% más que el mes anterior"
        else -> "Igual que el mes anterior"
    }
}

@Composable
private fun CategoryBreakdown(summary: MonthlySummary) {
    val categories = summary.byCategory.sortedBy { it.category.ordinal }
    Text("Por categoría", style = MaterialTheme.typography.titleLarge)
    TicketCard {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.weight(1f).aspectRatio(1f).semantics { contentDescription = "Gráfica de gastos por categoría" }) {
                var start = -90f
                val radius = size.minDimension / 2f
                val circle = Size(radius * 2, radius * 2)
                val origin = Offset((size.width - circle.width) / 2, (size.height - circle.height) / 2)
                categories.forEach { category ->
                    val degrees = (category.total.toBigDecimalShare(summary.total) * 360).toFloat()
                    drawArc(category.category.chartColor(), start, degrees, true, topLeft = origin, size = circle)
                    start += degrees
                }
                if (categories.size > 1) {
                    start = -90f
                    categories.forEach { category ->
                        val angle = Math.toRadians(start.toDouble())
                        drawLine(
                            Color.White, center,
                            center + Offset(cos(angle).toFloat() * radius, sin(angle).toFloat() * radius),
                            strokeWidth = 2.dp.toPx(),
                        )
                        start += (category.total.toBigDecimalShare(summary.total) * 360).toFloat()
                    }
                }
            }
            Column(Modifier.weight(1.14f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                categories.forEach { category ->
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.padding(top = 4.dp).size(9.dp).background(category.category.chartColor(), RoundedCornerShape(2.dp)))
                        Column {
                            Text("${category.category.label} ${(category.total.toBigDecimalShare(summary.total) * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(category.total.asCurrency(), color = TicketMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseRow(expense: Expense, open: () -> Unit) {
    val name = expense.description?.takeIf { it.isNotBlank() } ?: expense.category.label
    val date = runCatching { LocalDate.parse(expense.expenseDate).format(ShortDate).replace(".", "") }
        .getOrDefault(expense.expenseDate)
    Surface(Modifier.fillMaxWidth(), color = Color.White, shape = RoundedCornerShape(14.dp)) {
        Row(
            Modifier.clickable(onClick = open).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(44.dp).background(TicketMint, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Text(name.take(1).uppercase(), color = TicketGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text("$date · ${expense.category.label}", color = TicketMuted, style = MaterialTheme.typography.bodySmall)
            }
            Text(expense.amount.asCurrency(), fontWeight = FontWeight.Bold)
        }
    }
}

internal fun BigDecimal.asCurrency(): String = NumberFormat.getCurrencyInstance(Mexico).format(this)
internal fun YearMonth.displayMonth(): String = format(MonthFormat).replaceFirstChar { it.titlecase(Mexico) }

private fun BigDecimal.toBigDecimalShare(total: BigDecimal): Double =
    if (total.signum() > 0) divide(total, 6, RoundingMode.HALF_UP).toDouble() else 0.0

private fun ExpenseCategory.chartColor(): Color = when (this) {
    ExpenseCategory.COMIDA -> TicketGreen
    ExpenseCategory.SUPER -> Color(0xFF59A78A)
    ExpenseCategory.TRANSPORTE -> Color(0xFFD6A24A)
    ExpenseCategory.OTROS -> Color(0xFF8D95B9)
}

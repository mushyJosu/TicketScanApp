package com.upchiapas.ticketscan.features.expenses.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseCategory
import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.DashboardUiState
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Mexico = Locale.forLanguageTag("es-MX")
private val MonthFormat = DateTimeFormatter.ofPattern("MMMM uuuu", Mexico)

@Composable
fun DashboardScreen(
    name: String,
    state: DashboardUiState,
    onMonth: (YearMonth) -> Unit,
    onRefresh: () -> Unit,
    onRegister: () -> Unit,
    onAccount: () -> Unit,
    onScan: () -> Unit,
    onLinks: () -> Unit,
    onContact: () -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = ExpenseBackground, contentColor = ExpenseInk) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Hola, $name", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Tu resumen de gastos", color = ExpenseMuted)
                }
                TextButton(onClick = onAccount) { Text("Cuenta", color = ExpenseGreen) }
            }
            if (state.offline) {
                Box(Modifier.fillMaxWidth().background(Color(0xFFFFF3D9), RoundedCornerShape(10.dp)).padding(12.dp)) {
                    Text(
                        if (state.summary == null) "Sin conexión" else "Sin conexión · Mostrando datos guardados",
                        color = Color(0xFF8B641C),
                    )
                }
            }
            val summary = state.summary
            SummaryCard(
                state.month,
                summary,
                state.offline,
                onMonth,
            )
            if (state.refreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (state.error != null) {
                if (!state.offline || summary == null) Text(state.error, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onRefresh) { Text("Reintentar", color = ExpenseGreen) }
            }
            Button(
                onClick = onRegister,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ExpenseGreen, contentColor = Color.White),
                shape = RoundedCornerShape(16.dp),
            ) { Text("Registrar gasto") }
            TextButton(onClick = onScan) { Text("Escanear ticket") }
            Row {
                TextButton(onClick = onLinks) { Text("Vínculos") }
                TextButton(onClick = onContact) { Text("Contáctame") }
            }
            if (summary != null && summary.latest.isEmpty()) {
                Text("Todavía no hay gastos en este mes.", color = ExpenseMuted)
            }
            if (summary != null && summary.byCategory.isNotEmpty()) CategoryBreakdown(summary)
            if (summary != null && summary.latest.isNotEmpty()) {
                Text("Últimos gastos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                summary.latest.forEach { expense ->
                    DashboardCard {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(expense.description ?: expense.category.label, fontWeight = FontWeight.Bold)
                                Text("${expense.expenseDate} · ${expense.category.label}", color = ExpenseMuted)
                            }
                            Text(expense.amount.asCurrency(), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    month: YearMonth,
    summary: MonthlySummary?,
    offline: Boolean,
    onMonth: (YearMonth) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = if (offline) Color.White else Color(0xFF102B25),
        contentColor = if (offline) ExpenseInk else Color.White,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    month.format(MonthFormat).replaceFirstChar { it.titlecase(Mexico) },
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                )
                TextButton(
                    onClick = { onMonth(month.minusMonths(1)) },
                    enabled = month > YearMonth.of(1, 1),
                    modifier = Modifier.semantics { contentDescription = "Mes anterior" },
                ) { Text("‹", color = if (offline) ExpenseInk else Color.White) }
                TextButton(
                    onClick = { onMonth(month.plusMonths(1)) },
                    enabled = month < YearMonth.of(9999, 12),
                    modifier = Modifier.semantics { contentDescription = "Mes siguiente" },
                ) { Text("›", color = if (offline) ExpenseInk else Color.White) }
            }
            Text("Gasto total del mes")
            Text(
                summary?.total?.asCurrency() ?: "—",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            if (summary != null) {
                if (summary.reviewed) Text("Mes revisado por tu contador", fontWeight = FontWeight.Bold)
                Text(
                    if (offline) "Datos guardados en este dispositivo" else
                        "Mes anterior: ${summary.previousMonthTotal.asCurrency()}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdown(summary: MonthlySummary) {
    Text("Por categoría", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    DashboardCard {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(105.dp)) {
                var start = -90f
                if (summary.total.signum() > 0) {
                    summary.byCategory.forEach { category ->
                        val degrees = category.total.multiply(BigDecimal(360))
                            .divide(summary.total, 3, RoundingMode.HALF_UP).toFloat()
                        drawArc(category.category.chartColor(), start, degrees, useCenter = true)
                        start += degrees
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                summary.byCategory.forEach { category ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(category.category.chartColor(), RoundedCornerShape(2.dp)))
                        Text("${category.category.label} · ${category.total.asCurrency()}")
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), color = Color.White, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), content = content)
    }
}

private fun BigDecimal.asCurrency(): String = NumberFormat.getCurrencyInstance(Mexico).format(this)

private fun ExpenseCategory.chartColor(): Color = when (this) {
    ExpenseCategory.COMIDA -> ExpenseGreen
    ExpenseCategory.SUPER -> Color(0xFF56A287)
    ExpenseCategory.TRANSPORTE -> Color(0xFFD5A24B)
    ExpenseCategory.OTROS -> Color(0xFF9099BC)
}

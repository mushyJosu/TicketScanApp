package com.upchiapas.ticketscan.features.expenses.presentation.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseCategory
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.RegisterExpenseUiState
import com.upchiapas.ticketscan.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun RegisterExpenseScreen(
    state: RegisterExpenseUiState,
    onSubmit: (String, LocalDate, ExpenseCategory?, String) -> Unit,
    onBack: () -> Unit,
    initialAmount: String = "",
    initialDate: String? = null,
    onRescan: (() -> Unit)? = null,
) {
    var description by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf(initialAmount) }
    var dateValue by rememberSaveable { mutableStateOf(initialDate ?: LocalDate.now().toString()) }
    var category by rememberSaveable { mutableStateOf<ExpenseCategory?>(null) }
    val date = LocalDate.parse(dateValue)
    val context = LocalContext.current
    val scanned = initialAmount.isNotEmpty()

    TicketPage(spacing = 16, top = 20) {
        TicketHeading(
            if (scanned) "Confirmar gasto" else "Registrar gasto",
            if (scanned) "Revisa los datos detectados por OCR." else "Ingresa los datos del gasto.",
        )
        if (scanned) TicketNotice("Ticket reconocido · Revisa los campos")
        TicketField("Comercio", description, { description = it }, enabled = !state.saving,
            modifier = Modifier.testTag("expense-description"))
        TicketField("Monto total (MXN)", amount, { amount = it }, enabled = !state.saving,
            modifier = Modifier.testTag("expense-amount"), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Fecha", color = TicketMuted, style = MaterialTheme.typography.labelMedium)
            TextButton(
                onClick = {
                    DatePickerDialog(context, { _, year, month, day ->
                        dateValue = LocalDate.of(year, month + 1, day).toString()
                    }, date.year, date.monthValue - 1, date.dayOfMonth).show()
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                enabled = !state.saving,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.textButtonColors(containerColor = Color.White, contentColor = TicketInk),
                contentPadding = PaddingValues(horizontal = 15.dp),
            ) {
                Text(date.format(DateTimeFormatter.ofPattern("dd/MM/uuuu")), Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodyLarge)
            }
        }
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Categoría", color = TicketMuted, style = MaterialTheme.typography.labelMedium)
            ExpenseCategory.entries.chunked(2).forEach { options ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { option ->
                        val selected = category == option
                        Box(
                            Modifier.weight(1f).heightIn(min = 42.dp)
                                .background(if (selected) TicketGreen else Color.White, RoundedCornerShape(12.dp))
                                .selectable(selected, enabled = !state.saving, role = Role.RadioButton) { category = option }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(option.label, color = if (selected) Color.White else TicketInk, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
        state.error?.let { TicketNotice(it, error = true) }
        Spacer(Modifier.height(12.dp))
        TicketButton(if (state.saving) "Guardando…" else "Guardar gasto",
            { onSubmit(amount, date, category, description) }, enabled = !state.saving)
        TicketButton(
            if (scanned && onRescan != null) "Volver a escanear" else "Volver",
            if (scanned && onRescan != null) onRescan else onBack,
            enabled = !state.saving, secondary = true,
        )
    }
}

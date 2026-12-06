package com.upchiapas.ticketscan.features.expenses.presentation.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseCategory
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.RegisterExpenseUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter

internal val ExpenseBackground = Color(0xFFF5F8F6)
internal val ExpenseInk = Color(0xFF122C25)
internal val ExpenseMuted = Color(0xFF60746C)
internal val ExpenseGreen = Color(0xFF087F5B)
internal val ExpenseMint = Color(0xFFDDF3E8)

@Composable
fun RegisterExpenseScreen(
    state: RegisterExpenseUiState,
    onSubmit: (String, LocalDate, ExpenseCategory?, String) -> Unit,
    onBack: () -> Unit,
    initialAmount: String = "",
    initialDate: String? = null,
) {
    var description by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf(initialAmount) }
    var dateValue by rememberSaveable { mutableStateOf(initialDate ?: LocalDate.now().toString()) }
    var category by rememberSaveable { mutableStateOf<ExpenseCategory?>(null) }
    val date = LocalDate.parse(dateValue)
    val context = LocalContext.current

    Surface(Modifier.fillMaxSize(), color = ExpenseBackground, contentColor = ExpenseInk) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            Text("Registrar gasto", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Ingresa los datos del gasto.", color = ExpenseMuted)
            ExpenseField("Comercio o descripción", description, { description = it }, !state.saving, "expense-description")
            ExpenseField("Monto total (MXN)", amount, { amount = it }, !state.saving, "expense-amount", KeyboardType.Decimal)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Fecha", color = ExpenseMuted)
                Button(
                    onClick = {
                        DatePickerDialog(context, { _, year, month, day ->
                            dateValue = LocalDate.of(year, month + 1, day).toString()
                        }, date.year, date.monthValue - 1, date.dayOfMonth).show()
                    },
                    enabled = !state.saving,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ExpenseInk),
                ) { Text(date.format(DateTimeFormatter.ofPattern("dd/MM/uuuu"))) }
            }
            Text("Categoría", color = ExpenseMuted, fontWeight = FontWeight.SemiBold)
            ExpenseCategory.entries.chunked(2).forEach { options ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { option ->
                        val selected = category == option
                        Button(
                            onClick = { category = option },
                            enabled = !state.saving,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) ExpenseGreen else Color.White,
                                contentColor = if (selected) Color.White else ExpenseInk,
                            ),
                        ) { Text(option.label) }
                    }
                }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { onSubmit(amount, date, category, description) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                enabled = !state.saving,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ExpenseGreen, contentColor = Color.White),
            ) { Text(if (state.saving) "Guardando…" else "Guardar gasto") }
            TextButton(onClick = onBack, enabled = !state.saving, modifier = Modifier.fillMaxWidth()) {
                Text("Volver", color = ExpenseGreen)
            }
        }
    }
}

@Composable
private fun ExpenseField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    enabled: Boolean,
    tag: String,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag(tag),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = ExpenseGreen,
        ),
    )
}

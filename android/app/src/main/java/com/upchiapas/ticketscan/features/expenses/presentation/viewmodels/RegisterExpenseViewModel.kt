package com.upchiapas.ticketscan.features.expenses.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseCategory
import com.upchiapas.ticketscan.features.expenses.domain.usescases.CreateExpenseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterExpenseUiState(
    val saving: Boolean = false,
    val error: String? = null,
    val savedMonth: YearMonth? = null,
)

@HiltViewModel
class RegisterExpenseViewModel @Inject constructor(
    private val createExpense: CreateExpenseUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(RegisterExpenseUiState())
    val state = mutableState.asStateFlow()

    fun submit(amount: String, date: LocalDate, category: ExpenseCategory?, description: String) {
        if (mutableState.value.saving || mutableState.value.savedMonth != null) return
        mutableState.value = RegisterExpenseUiState(saving = true)
        viewModelScope.launch {
            mutableState.value = createExpense(amount, date, category, description).fold(
                onSuccess = { RegisterExpenseUiState(savedMonth = YearMonth.from(date)) },
                onFailure = { RegisterExpenseUiState(error = it.message) },
            )
        }
    }
}

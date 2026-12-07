package com.upchiapas.ticketscan.features.expenses.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.features.expenses.domain.entities.Expense
import com.upchiapas.ticketscan.features.expenses.domain.usescases.ListExpensesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExpenseHistoryUiState(
    val month: YearMonth? = null,
    val expenses: List<Expense>? = null,
    val loading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class ExpenseHistoryViewModel @Inject constructor(
    private val listExpenses: ListExpensesUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(ExpenseHistoryUiState())
    val state = mutableState.asStateFlow()
    private var request: Job? = null

    fun removeDeleted(id: Int) {
        request?.cancel()
        request = null
        val current = state.value
        mutableState.value = current.copy(loading = false, expenses = current.expenses?.filterNot { it.id == id })
    }

    fun load(month: YearMonth) {
        val previous = state.value
        if (previous.month == month && request?.isActive == true) return
        request?.cancel()
        val current = ExpenseHistoryUiState(month = month, expenses = previous.expenses.takeIf { previous.month == month })
        mutableState.value = current
        request = viewModelScope.launch {
            mutableState.value = listExpenses(month).fold(
                onSuccess = { current.copy(expenses = it, loading = false) },
                onFailure = { current.copy(loading = false, error = it.message) },
            )
        }
    }
}

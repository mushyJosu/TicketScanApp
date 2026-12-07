package com.upchiapas.ticketscan.features.expenses.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.features.expenses.domain.entities.Expense
import com.upchiapas.ticketscan.features.expenses.domain.usescases.DeleteExpenseUseCase
import com.upchiapas.ticketscan.features.expenses.domain.usescases.GetExpenseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExpenseDetailUiState(
    val expense: Expense? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val deleting: Boolean = false,
    val deleted: Boolean = false,
    val deleteError: String? = null,
)

@HiltViewModel
class ExpenseDetailViewModel @Inject constructor(
    private val getExpense: GetExpenseUseCase,
    private val deleteExpense: DeleteExpenseUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(ExpenseDetailUiState())
    val state = mutableState.asStateFlow()

    fun delete(expense: Expense) {
        if (state.value.loading || state.value.deleting || state.value.deleted) return
        mutableState.update { it.copy(expense = expense, deleting = true, deleteError = null) }
        viewModelScope.launch {
            val result = deleteExpense(expense)
            mutableState.update {
                it.copy(
                    deleting = false,
                    deleted = result.isSuccess,
                    deleteError = result.exceptionOrNull()?.let { error ->
                        error.message ?: "No se pudo eliminar el gasto."
                    },
                )
            }
        }
    }

    fun clearDeleteError() {
        mutableState.update { it.copy(deleteError = null) }
    }

    fun load(id: Int) {
        if (state.value.loading || state.value.deleting || state.value.deleted) return
        mutableState.value = ExpenseDetailUiState(loading = true)
        viewModelScope.launch {
            mutableState.value = getExpense(id).fold(
                onSuccess = { ExpenseDetailUiState(expense = it) },
                onFailure = { ExpenseDetailUiState(error = it.message ?: "No se pudo cargar el gasto.") },
            )
        }
    }
}

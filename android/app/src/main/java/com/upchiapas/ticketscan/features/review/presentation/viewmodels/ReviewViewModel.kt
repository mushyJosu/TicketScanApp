package com.upchiapas.ticketscan.features.review.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary
import com.upchiapas.ticketscan.features.links.domain.entities.LinkPerson
import com.upchiapas.ticketscan.features.review.domain.usescases.GetClientSummaryUseCase
import com.upchiapas.ticketscan.features.review.domain.usescases.MarkMonthReviewedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewUiState(
    val busy: Boolean = false,
    val feedback: String? = null,
    val selected: LinkPerson? = null,
    val month: YearMonth = YearMonth.now(),
    val summary: MonthlySummary? = null,
)

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val getSummary: GetClientSummaryUseCase,
    private val markReviewed: MarkMonthReviewedUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(ReviewUiState())
    val state = mutableState.asStateFlow()

    fun select(client: LinkPerson) = perform {
        mutableState.update { it.copy(selected = client, summary = null) }
        loadSummary(client, state.value.month)
    }

    fun changeMonth(month: YearMonth) = perform {
        mutableState.update { it.copy(month = month, summary = null) }
        state.value.selected?.let { loadSummary(it, month) }
    }

    fun review() = perform {
        val current = state.value
        val client = current.selected ?: return@perform
        markReviewed(client.id, current.month).getOrThrow()
        loadSummary(client, current.month)
        mutableState.update { it.copy(feedback = "Mes marcado como revisado.") }
    }

    private suspend fun loadSummary(client: LinkPerson, month: YearMonth) {
        val summary = getSummary(client.id, month).getOrThrow()
        mutableState.update { it.copy(summary = summary) }
    }

    private fun perform(action: suspend () -> Unit) {
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true, feedback = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                mutableState.update { it.copy(feedback = error.message ?: "No se pudo completar la operación.") }
            } finally {
                mutableState.update { it.copy(busy = false) }
            }
        }
    }
}

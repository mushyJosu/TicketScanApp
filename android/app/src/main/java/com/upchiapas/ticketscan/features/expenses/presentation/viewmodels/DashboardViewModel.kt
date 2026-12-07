package com.upchiapas.ticketscan.features.expenses.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary
import com.upchiapas.ticketscan.features.expenses.domain.usescases.GetMonthlySummaryUseCase
import com.upchiapas.ticketscan.features.expenses.domain.usescases.RefreshSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val month: YearMonth = YearMonth.now(),
    val summary: MonthlySummary? = null,
    val refreshing: Boolean = true,
    val error: String? = null,
    val offline: Boolean = false,
    val cacheError: String? = null,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getMonthlySummary: GetMonthlySummaryUseCase,
    private val refreshSummary: RefreshSummaryUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(DashboardUiState())
    val state = mutableState.asStateFlow()
    private var observer: Job? = null
    private var refreshJob: Job? = null

    init {
        showMonth(mutableState.value.month)
    }

    fun showMonth(month: YearMonth) {
        observer?.cancel()
        refreshJob?.cancel()
        refreshJob = null
        mutableState.value = DashboardUiState(month = month)
        observer = viewModelScope.launch {
            getMonthlySummary(month).collect { result ->
                mutableState.update { current ->
                    current.copy(
                        summary = result.getOrElse { current.summary },
                        cacheError = result.exceptionOrNull()?.message,
                    )
                }
            }
        }
        refresh()
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        val month = mutableState.value.month
        mutableState.update { it.copy(refreshing = true, error = null, offline = false) }
        refreshJob = viewModelScope.launch {
            val error = refreshSummary(month).exceptionOrNull()
            mutableState.update {
                it.copy(refreshing = false, error = error?.message, offline = error == AppException.Network)
            }
        }
    }
}

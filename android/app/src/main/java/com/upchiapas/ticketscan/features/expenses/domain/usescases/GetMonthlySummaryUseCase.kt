package com.upchiapas.ticketscan.features.expenses.domain.usescases

import com.upchiapas.ticketscan.features.expenses.domain.repositories.ExpenseRepository
import java.time.YearMonth
import javax.inject.Inject

class GetMonthlySummaryUseCase @Inject constructor(private val repository: ExpenseRepository) {
    operator fun invoke(month: YearMonth) = repository.observeMonthlySummary(month)
}

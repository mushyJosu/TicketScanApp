package com.upchiapas.ticketscan.features.expenses.domain.usescases

import com.upchiapas.ticketscan.features.expenses.domain.repositories.ExpenseRepository
import javax.inject.Inject

class GetExpenseUseCase @Inject constructor(private val repository: ExpenseRepository) {
    suspend operator fun invoke(id: Int) = repository.getExpense(id)
}

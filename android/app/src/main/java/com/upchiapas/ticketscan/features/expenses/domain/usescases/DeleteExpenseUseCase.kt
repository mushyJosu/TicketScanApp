package com.upchiapas.ticketscan.features.expenses.domain.usescases

import com.upchiapas.ticketscan.features.expenses.domain.entities.Expense
import com.upchiapas.ticketscan.features.expenses.domain.repositories.ExpenseRepository
import javax.inject.Inject

class DeleteExpenseUseCase @Inject constructor(private val repository: ExpenseRepository) {
    suspend operator fun invoke(expense: Expense): Result<Unit> = repository.deleteExpense(expense)
}

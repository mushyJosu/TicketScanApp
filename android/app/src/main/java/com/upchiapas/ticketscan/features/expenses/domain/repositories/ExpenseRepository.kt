package com.upchiapas.ticketscan.features.expenses.domain.repositories

import com.upchiapas.ticketscan.features.expenses.domain.entities.Expense
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseDraft
import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    suspend fun createExpense(draft: ExpenseDraft): Result<Expense>
    suspend fun listExpenses(month: YearMonth): Result<List<Expense>>
    suspend fun getExpense(id: Int): Result<Expense>
    suspend fun deleteExpense(expense: Expense): Result<Unit>
    fun observeMonthlySummary(month: YearMonth): Flow<Result<MonthlySummary?>>
    suspend fun refreshMonthlySummary(month: YearMonth): Result<Unit>
}

package com.upchiapas.ticketscan.features.expenses.domain.usescases

import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.features.expenses.domain.entities.Expense
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseCategory
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseDraft
import com.upchiapas.ticketscan.features.expenses.domain.repositories.ExpenseRepository
import java.time.LocalDate
import javax.inject.Inject

class CreateExpenseUseCase @Inject constructor(private val repository: ExpenseRepository) {
    suspend operator fun invoke(
        amount: String,
        date: LocalDate,
        category: ExpenseCategory?,
        description: String,
    ): Result<Expense> {
        val normalized = amount.trim().replace(',', '.')
        if (!AMOUNT_PATTERN.matches(normalized) || category == null || description.trim().length > 255) {
            return Result.failure(AppException.InvalidInput)
        }
        val decimal = normalized.toBigDecimal()
        if (decimal.signum() <= 0) return Result.failure(AppException.InvalidInput)

        return repository.createExpense(
            ExpenseDraft(decimal, date, category, description.trim().ifEmpty { null }),
        )
    }

    private companion object {
        val AMOUNT_PATTERN = Regex("[0-9]{1,10}(\\.[0-9]{1,2})?")
    }
}

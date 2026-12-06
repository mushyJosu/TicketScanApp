package com.upchiapas.ticketscan.features.expenses.domain.entities

import java.math.BigDecimal
import java.time.LocalDate

enum class ExpenseCategory(val apiValue: String, val label: String) {
    COMIDA("comida", "Comida"),
    SUPER("super", "Súper"),
    TRANSPORTE("transporte", "Transporte"),
    OTROS("otros", "Otros");

    companion object {
        fun fromApiValue(value: String): ExpenseCategory =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: OTROS
    }
}

data class Expense(
    val id: Int,
    val amount: BigDecimal,
    val expenseDate: String,
    val category: ExpenseCategory,
    val description: String?,
)

data class ExpenseDraft(
    val amount: BigDecimal,
    val date: LocalDate,
    val category: ExpenseCategory,
    val description: String?,
)

data class CategoryTotal(
    val category: ExpenseCategory,
    val total: BigDecimal,
)

data class MonthlySummary(
    val month: String,
    val total: BigDecimal,
    val previousMonthTotal: BigDecimal,
    val byCategory: List<CategoryTotal>,
    val latest: List<Expense>,
    val reviewed: Boolean,
    val reviewedAt: String?,
)

package com.upchiapas.ticketscan.features.expenses.data.datasources.remote.mapper

import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.CategoryTotalDto
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.ExpenseResponseDto
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.MonthlySummaryDto
import com.upchiapas.ticketscan.features.expenses.domain.entities.CategoryTotal
import com.upchiapas.ticketscan.features.expenses.domain.entities.Expense
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseCategory
import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary

fun ExpenseResponseDto.toDomain(): Expense = Expense(
    id = id,
    amount = amount.toBigDecimal(),
    expenseDate = expenseDate,
    category = ExpenseCategory.fromApiValue(category),
    description = description,
)

fun CategoryTotalDto.toDomain(): CategoryTotal = CategoryTotal(
    category = ExpenseCategory.fromApiValue(category),
    total = total.toBigDecimal(),
)

fun MonthlySummaryDto.toDomain(): MonthlySummary = MonthlySummary(
    month = month,
    total = total.toBigDecimal(),
    previousMonthTotal = previousMonthTotal.toBigDecimal(),
    byCategory = byCategory.map { it.toDomain() },
    latest = latest.map { it.toDomain() },
    reviewed = reviewed,
    reviewedAt = reviewedAt,
)

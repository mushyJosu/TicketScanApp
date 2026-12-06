package com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExpenseRequestDto(
    val amount: String,
    @SerialName("expense_date") val expenseDate: String,
    val category: String,
    val description: String? = null,
)

@Serializable
data class ExpenseResponseDto(
    val id: Int,
    val amount: String,
    @SerialName("expense_date") val expenseDate: String,
    val category: String,
    val description: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class CategoryTotalDto(
    val category: String,
    val total: String,
)

@Serializable
data class MonthlySummaryDto(
    val month: String,
    val total: String,
    @SerialName("previous_month_total") val previousMonthTotal: String,
    @SerialName("by_category") val byCategory: List<CategoryTotalDto>,
    val latest: List<ExpenseResponseDto>,
    val reviewed: Boolean,
    @SerialName("reviewed_at") val reviewedAt: String? = null,
)

package com.upchiapas.ticketscan.features.review.domain.repositories

import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary
import java.time.YearMonth

interface ReviewRepository {
    suspend fun summary(client: Int, month: YearMonth): Result<MonthlySummary>
    suspend fun review(client: Int, month: YearMonth): Result<Unit>
}

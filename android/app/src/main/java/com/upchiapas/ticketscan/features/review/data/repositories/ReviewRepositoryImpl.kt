package com.upchiapas.ticketscan.features.review.data.repositories

import com.upchiapas.ticketscan.core.data.networkResult
import com.upchiapas.ticketscan.features.review.data.datasources.remote.api.ReviewApi
import com.upchiapas.ticketscan.features.review.data.datasources.remote.models.MonthDto
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.mapper.toDomain
import java.time.YearMonth
import com.upchiapas.ticketscan.features.review.domain.repositories.ReviewRepository
import javax.inject.Inject

class ReviewRepositoryImpl @Inject constructor(private val api: ReviewApi) : ReviewRepository {
    override suspend fun summary(client: Int, month: YearMonth) = networkResult { api.summary(client, month.toString()).toDomain() }
    override suspend fun review(client: Int, month: YearMonth) = networkResult { api.review(client, MonthDto(month.toString())) }
}

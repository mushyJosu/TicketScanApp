package com.upchiapas.ticketscan.features.review.domain.usescases

import com.upchiapas.ticketscan.features.review.domain.repositories.ReviewRepository
import java.time.YearMonth
import javax.inject.Inject

class MarkMonthReviewedUseCase @Inject constructor(private val repository: ReviewRepository) {
    suspend operator fun invoke(client: Int, month: YearMonth) = repository.review(client, month)
}

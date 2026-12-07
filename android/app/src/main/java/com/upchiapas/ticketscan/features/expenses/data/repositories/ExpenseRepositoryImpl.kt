package com.upchiapas.ticketscan.features.expenses.data.repositories

import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.common.toAppException
import com.upchiapas.ticketscan.core.database.CacheCleaner
import com.upchiapas.ticketscan.core.database.MonthlySummaryDao
import com.upchiapas.ticketscan.core.database.MonthlySummaryEntity
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.api.ExpenseApi
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.mapper.toDomain
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.ExpenseRequestDto
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.MonthlySummaryDto
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseDraft
import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary
import com.upchiapas.ticketscan.features.expenses.domain.repositories.ExpenseRepository
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class ExpenseRepositoryImpl @Inject constructor(
    private val api: ExpenseApi,
    private val dao: MonthlySummaryDao,
    private val cacheCleaner: CacheCleaner,
    private val sessions: SessionStorage,
    private val json: Json,
) : ExpenseRepository {
    override suspend fun createExpense(draft: ExpenseDraft) = result {
        val session = sessions.current() ?: throw AppException.SessionExpired
        val body = ExpenseRequestDto(
            amount = draft.amount.setScale(2).toPlainString(),
            expenseDate = draft.date.toString(),
            category = draft.category.apiValue,
            description = draft.description,
        )
        api.createExpense("Bearer ${session.token}", body).toDomain()
    }

    override fun observeMonthlySummary(month: YearMonth): Flow<MonthlySummary?> {
        val userId = sessions.current()?.userId ?: return flowOf(null)
        return dao.observeSummary(userId, month.toString()).map { entry ->
            entry?.let { runCatching { json.decodeFromString<MonthlySummaryDto>(it.summaryJson).toDomain() }.getOrNull() }
        }
    }

    override suspend fun refreshMonthlySummary(month: YearMonth) = result {
        val session = sessions.current() ?: throw AppException.SessionExpired
        val summary = api.getMonthlySummary("Bearer ${session.token}", month.toString())
        summary.toDomain()
        cacheCleaner.saveIfCurrent(
            MonthlySummaryEntity(session.userId, month.toString(), json.encodeToString(summary)),
        ) { session.token == sessions.current()?.token }
    }

    private inline fun <T> result(action: () -> T): Result<T> = try {
        Result.success(action())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error.toAppException())
    }
}

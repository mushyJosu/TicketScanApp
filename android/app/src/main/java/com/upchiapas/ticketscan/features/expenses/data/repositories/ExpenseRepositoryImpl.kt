package com.upchiapas.ticketscan.features.expenses.data.repositories

import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.common.toAppException
import com.upchiapas.ticketscan.core.data.networkResult
import com.upchiapas.ticketscan.core.database.CacheCleaner
import com.upchiapas.ticketscan.core.database.MonthlySummaryDao
import com.upchiapas.ticketscan.core.database.MonthlySummaryEntity
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.api.ExpenseApi
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.mapper.toDomain
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.ExpenseRequestDto
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.MonthlySummaryDto
import com.upchiapas.ticketscan.features.expenses.domain.entities.Expense
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseDraft
import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary
import com.upchiapas.ticketscan.features.expenses.domain.repositories.ExpenseRepository
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class ExpenseRepositoryImpl @Inject constructor(
    private val api: ExpenseApi,
    private val dao: MonthlySummaryDao,
    private val cacheCleaner: CacheCleaner,
    private val sessions: SessionStorage,
    private val json: Json,
) : ExpenseRepository {
    private val summaryLock = Mutex()

    override suspend fun createExpense(draft: ExpenseDraft) = networkResult {
        val session = sessions.current() ?: throw AppException.SessionExpired
        val body = ExpenseRequestDto(
            amount = draft.amount.setScale(2).toPlainString(),
            expenseDate = draft.date.toString(),
            category = draft.category.apiValue,
            description = draft.description,
        )
        api.createExpense("Bearer ${session.token}", body).toDomain()
    }

    override suspend fun listExpenses(month: YearMonth) = networkResult {
        val session = sessions.current() ?: throw AppException.SessionExpired
        api.listExpenses("Bearer ${session.token}", month.toString()).map { it.toDomain() }
    }

    override suspend fun getExpense(id: Int) = networkResult {
        val session = sessions.current() ?: throw AppException.SessionExpired
        api.getExpense("Bearer ${session.token}", id).toDomain()
    }

    override suspend fun deleteExpense(expense: Expense) = networkResult {
        val session = sessions.current() ?: throw AppException.SessionExpired
        val month = YearMonth.from(LocalDate.parse(expense.expenseDate))
        val affectedMonths = listOf(month.toString(), month.plusMonths(1).toString())
        summaryLock.withLock {
            if (sessions.current()?.token != session.token) throw AppException.SessionExpired
            try {
                api.deleteExpense("Bearer ${session.token}", expense.id)
            } catch (error: HttpException) {
                // The expense is already absent for this account, including after a retried deletion.
                if (error.code() != 404) throw error
            }
            withContext(NonCancellable) {
                // A cache failure after a successful DELETE must not report the expense as still saved.
                runCatching {
                    cacheCleaner.invalidateIfCurrent(session.userId, affectedMonths) {
                        session.token == sessions.current()?.token
                    }
                }
            }
        }
        Unit
    }

    override fun observeMonthlySummary(month: YearMonth): Flow<Result<MonthlySummary?>> {
        val userId = sessions.current()?.userId ?: return flowOf(Result.success(null))
        return dao.observeSummary(userId, month.toString())
            .map { entry ->
                networkResult { entry?.let { json.decodeFromString<MonthlySummaryDto>(it.summaryJson).toDomain() } }
            }
            .catch { error ->
                if (error is Exception) emit(Result.failure(error.toAppException())) else throw error
            }
    }

    override suspend fun refreshMonthlySummary(month: YearMonth) = networkResult {
        val session = sessions.current() ?: throw AppException.SessionExpired
        summaryLock.withLock {
            if (sessions.current()?.token != session.token) throw AppException.SessionExpired
            val summary = api.getMonthlySummary("Bearer ${session.token}", month.toString())
            summary.toDomain()
            cacheCleaner.saveIfCurrent(
                MonthlySummaryEntity(session.userId, month.toString(), json.encodeToString(summary)),
            ) { session.token == sessions.current()?.token }
        }
    }
}

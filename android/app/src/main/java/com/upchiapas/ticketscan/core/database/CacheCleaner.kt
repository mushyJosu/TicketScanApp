package com.upchiapas.ticketscan.core.database

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class CacheCleaner @Inject constructor(private val dao: MonthlySummaryDao) {
    private val mutex = Mutex()

    suspend fun saveIfCurrent(summary: MonthlySummaryEntity, isCurrent: () -> Boolean) {
        mutex.withLock {
            if (isCurrent()) dao.upsert(summary)
        }
    }

    suspend fun invalidateIfCurrent(userId: Int, months: List<String>, isCurrent: () -> Boolean) {
        mutex.withLock {
            if (isCurrent()) dao.invalidateMonths(userId, months)
        }
    }

    suspend fun clear(endSession: suspend () -> Unit) {
        mutex.withLock {
            dao.clearAll()
            endSession()
        }
    }
}

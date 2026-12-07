package com.upchiapas.ticketscan.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MonthlySummaryDao {

    @Query("SELECT * FROM monthly_summaries WHERE userId = :userId AND month = :month LIMIT 1")
    fun observeSummary(userId: Int, month: String): Flow<MonthlySummaryEntity?>

    @Upsert
    suspend fun upsert(entity: MonthlySummaryEntity)

    @Query("DELETE FROM monthly_summaries WHERE userId = :userId AND month IN (:months)")
    suspend fun invalidateMonths(userId: Int, months: List<String>)

    @Query("DELETE FROM monthly_summaries")
    suspend fun clearAll()
}

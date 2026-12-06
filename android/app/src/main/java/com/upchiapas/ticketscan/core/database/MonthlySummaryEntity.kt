package com.upchiapas.ticketscan.core.database

import androidx.room.Entity

/**
 * Caché local del resumen mensual por usuario y mes (YYYY-MM).
 */
@Entity(
    tableName = "monthly_summaries",
    primaryKeys = ["userId", "month"],
)
data class MonthlySummaryEntity(
    val userId: Int,
    val month: String,
    val summaryJson: String,
)

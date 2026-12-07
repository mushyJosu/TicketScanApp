package com.upchiapas.ticketscan.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [MonthlySummaryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun monthlySummaryDao(): MonthlySummaryDao
}

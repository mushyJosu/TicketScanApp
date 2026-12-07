package com.upchiapas.ticketscan.core.database.di

import android.content.Context
import androidx.room.Room
import com.upchiapas.ticketscan.core.database.AppDatabase
import com.upchiapas.ticketscan.core.database.MonthlySummaryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "ticketscan.db",
    ).build()

    @Provides
    fun provideMonthlySummaryDao(
        database: AppDatabase,
    ): MonthlySummaryDao = database.monthlySummaryDao()
}

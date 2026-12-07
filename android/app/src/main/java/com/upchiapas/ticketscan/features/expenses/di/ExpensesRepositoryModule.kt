package com.upchiapas.ticketscan.features.expenses.di

import com.upchiapas.ticketscan.features.expenses.data.repositories.ExpenseRepositoryImpl
import com.upchiapas.ticketscan.features.expenses.domain.repositories.ExpenseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ExpensesRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindExpenseRepository(
        impl: ExpenseRepositoryImpl,
    ): ExpenseRepository
}

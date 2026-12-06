package com.upchiapas.ticketscan.core.session.di

import com.upchiapas.ticketscan.core.session.data.DataStoreSessionStorage
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {
    @Binds
    @Singleton
    abstract fun bindSessionStorage(implementation: DataStoreSessionStorage): SessionStorage
}

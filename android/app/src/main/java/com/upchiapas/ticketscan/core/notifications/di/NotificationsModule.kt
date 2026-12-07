package com.upchiapas.ticketscan.core.notifications.di

import com.upchiapas.ticketscan.core.notifications.data.datasources.remote.api.DeviceApi
import com.upchiapas.ticketscan.core.notifications.data.repositories.DeviceRepositoryImpl
import com.upchiapas.ticketscan.core.notifications.domain.repositories.DeviceRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationsModule {
    @Binds
    abstract fun bindRepository(implementation: DeviceRepositoryImpl): DeviceRepository

    companion object {
        @Provides
        fun provideApi(retrofit: Retrofit): DeviceApi = retrofit.create(DeviceApi::class.java)
    }
}

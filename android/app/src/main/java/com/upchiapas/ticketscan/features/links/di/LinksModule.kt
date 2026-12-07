package com.upchiapas.ticketscan.features.links.di

import com.upchiapas.ticketscan.features.links.data.datasources.remote.api.LinksApi
import com.upchiapas.ticketscan.features.links.data.repositories.LinksRepositoryImpl
import com.upchiapas.ticketscan.features.links.domain.repositories.LinksRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class LinksModule {
    @Binds
    abstract fun bindRepository(implementation: LinksRepositoryImpl): LinksRepository

    companion object {
        @Provides
        fun provideApi(retrofit: Retrofit): LinksApi = retrofit.create(LinksApi::class.java)
    }
}

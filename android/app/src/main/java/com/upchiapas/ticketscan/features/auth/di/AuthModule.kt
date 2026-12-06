package com.upchiapas.ticketscan.features.auth.di

import com.upchiapas.ticketscan.features.auth.data.datasources.remote.api.AuthApi
import com.upchiapas.ticketscan.features.auth.data.repositories.AuthRepositoryImpl
import com.upchiapas.ticketscan.features.auth.domain.repositories.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    @Binds
    abstract fun bindAuthRepository(implementation: AuthRepositoryImpl): AuthRepository

    companion object {
        @Provides
        fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)
    }
}

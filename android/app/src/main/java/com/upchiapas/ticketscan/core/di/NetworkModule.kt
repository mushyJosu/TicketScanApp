package com.upchiapas.ticketscan.core.di

import com.upchiapas.ticketscan.BuildConfig
import com.upchiapas.ticketscan.core.network.AuthInterceptor
import com.upchiapas.ticketscan.core.network.UnauthorizedInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideRetrofit(auth: AuthInterceptor, unauthorized: UnauthorizedInterceptor, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(OkHttpClient.Builder().addInterceptor(auth).addInterceptor(unauthorized).build())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}

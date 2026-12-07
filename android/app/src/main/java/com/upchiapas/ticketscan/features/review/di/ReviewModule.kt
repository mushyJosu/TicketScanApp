package com.upchiapas.ticketscan.features.review.di

import com.upchiapas.ticketscan.features.review.data.datasources.remote.api.ReviewApi
import com.upchiapas.ticketscan.features.review.data.repositories.ReviewRepositoryImpl
import com.upchiapas.ticketscan.features.review.domain.repositories.ReviewRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class ReviewModule {
    @Binds
    abstract fun bindRepository(implementation: ReviewRepositoryImpl): ReviewRepository

    companion object {
        @Provides
        fun provideApi(retrofit: Retrofit): ReviewApi = retrofit.create(ReviewApi::class.java)
    }
}

package com.upchiapas.ticketscan.features.contact.di

import com.upchiapas.ticketscan.features.contact.data.datasources.remote.api.ContactApi
import com.upchiapas.ticketscan.features.contact.data.repositories.ContactRepositoryImpl
import com.upchiapas.ticketscan.features.contact.domain.repositories.ContactRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class ContactModule {
    @Binds
    abstract fun bindRepository(implementation: ContactRepositoryImpl): ContactRepository

    companion object {
        @Provides
        fun provideApi(retrofit: Retrofit): ContactApi = retrofit.create(ContactApi::class.java)
    }
}

package com.upchiapas.ticketscan.features.scan.di

import com.upchiapas.ticketscan.features.scan.data.repositories.ScanRepositoryImpl
import com.upchiapas.ticketscan.features.scan.domain.repositories.ScanRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ScanModule {
    @Binds abstract fun bindRepository(implementation: ScanRepositoryImpl): ScanRepository
}

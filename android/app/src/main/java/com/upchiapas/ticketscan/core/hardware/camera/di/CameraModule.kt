package com.upchiapas.ticketscan.core.hardware.camera.di

import com.upchiapas.ticketscan.core.hardware.camera.data.CameraRepositoryImpl
import com.upchiapas.ticketscan.core.hardware.camera.domain.CameraRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CameraModule {
    @Binds
    abstract fun bindCamera(implementation: CameraRepositoryImpl): CameraRepository
}

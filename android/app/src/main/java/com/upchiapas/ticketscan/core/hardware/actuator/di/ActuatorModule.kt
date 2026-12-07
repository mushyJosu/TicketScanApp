package com.upchiapas.ticketscan.core.hardware.actuator.di

import com.upchiapas.ticketscan.core.hardware.actuator.data.ActuatorRepositoryImpl
import com.upchiapas.ticketscan.core.hardware.actuator.domain.ActuatorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ActuatorModule {
    @Binds
    abstract fun bindActuator(implementation: ActuatorRepositoryImpl): ActuatorRepository
}

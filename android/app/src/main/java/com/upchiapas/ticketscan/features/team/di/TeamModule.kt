package com.upchiapas.ticketscan.features.team.di

import com.upchiapas.ticketscan.features.team.data.TeamApi
import com.upchiapas.ticketscan.features.team.data.TeamRepositoryImpl
import com.upchiapas.ticketscan.features.team.domain.TeamRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class TeamModule {
    @Binds abstract fun bindRepository(implementation: TeamRepositoryImpl): TeamRepository

    companion object {
        @Provides fun api(retrofit: Retrofit): TeamApi = retrofit.create(TeamApi::class.java)
    }
}

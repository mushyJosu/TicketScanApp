package com.upchiapas.ticketscan.features.auth.domain.repositories

import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<UserProfile>
}

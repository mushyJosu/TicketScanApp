package com.upchiapas.ticketscan.features.auth.domain.repositories

import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<UserProfile>
    suspend fun register(name: String, email: String, password: String, role: UserRole): Result<Unit>
    suspend fun restoreSession(): Result<UserProfile?>
    suspend fun logout(expectedToken: String? = null): Result<Boolean>
}

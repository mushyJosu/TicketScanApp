package com.upchiapas.ticketscan.features.auth.data.repositories

import com.upchiapas.ticketscan.core.common.toAppException
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.api.AuthApi
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.LoginRequest
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import com.upchiapas.ticketscan.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

class AuthRepositoryImpl @Inject constructor(private val api: AuthApi) : AuthRepository {
    override suspend fun login(email: String, password: String): Result<UserProfile> = try {
        val login = api.login(LoginRequest(email, password))
        val profile = api.profile("Bearer ${login.accessToken}")
        val role = when (profile.role) {
            "cliente" -> UserRole.CLIENTE
            "contador" -> UserRole.CONTADOR
            else -> error("Rol desconocido")
        }
        Result.success(UserProfile(profile.name, role))
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error.toAppException())
    }
}

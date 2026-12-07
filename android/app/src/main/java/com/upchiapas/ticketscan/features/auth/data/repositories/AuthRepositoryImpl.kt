package com.upchiapas.ticketscan.features.auth.data.repositories

import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.data.networkResult
import com.upchiapas.ticketscan.core.session.domain.Session
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.api.AuthApi
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.LoginRequest
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.ProfileResponse
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.RegisterRequest
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import com.upchiapas.ticketscan.features.auth.domain.repositories.AuthRepository
import java.io.IOException
import javax.inject.Inject
import retrofit2.HttpException

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val storage: SessionStorage,
) : AuthRepository {
    override suspend fun login(email: String, password: String): Result<UserProfile> = networkResult(authenticated = false, conflict = AppException.EmailInUse) {
        authenticate(email, password)
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        role: UserRole,
    ): Result<Unit> = networkResult(authenticated = false, conflict = AppException.EmailInUse) {
        api.register(RegisterRequest(name, email, password, role.apiValue))
    }

    override suspend fun restoreSession(): Result<UserProfile?> = networkResult(authenticated = false, conflict = AppException.EmailInUse) {
        val session = storage.restore() ?: return@networkResult null
        try {
            val updated = api.profile().toSession(session.token)
            storage.save(updated)
            updated.toProfile()
        } catch (error: HttpException) {
            if (error.code() != 401) throw error
            storage.clear(session.token)
            throw AppException.SessionExpired
        } catch (_: IOException) {
            session.toProfile()
        }
    }

    override suspend fun logout(expectedToken: String?): Result<Boolean> = networkResult(authenticated = false, conflict = AppException.EmailInUse) {
        storage.clear(expectedToken)
    }

    private suspend fun authenticate(email: String, password: String): UserProfile {
        val token = api.login(LoginRequest(email, password)).accessToken
        val session = api.profile("Bearer ${token}").toSession(token)
        val profile = session.toProfile()
        storage.save(session)
        return profile
    }
}

private fun ProfileResponse.toSession(token: String) = Session(token, id, name, role)

private fun Session.toProfile(): UserProfile {
    val userRole = UserRole.entries.firstOrNull { it.apiValue == role } ?: throw AppException.Unknown
    return UserProfile(userId, name, userRole)
}

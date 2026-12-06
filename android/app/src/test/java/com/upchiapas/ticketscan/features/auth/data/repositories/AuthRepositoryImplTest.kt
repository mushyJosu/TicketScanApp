package com.upchiapas.ticketscan.features.auth.data.repositories

import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.api.AuthApi
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.LoginRequest
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.LoginResponse
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.ProfileResponse
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AuthRepositoryImplTest {
    @Test
    fun consultaElPerfilConElTokenYMapeaAmbosRoles() = runBlocking {
        for ((apiRole, domainRole) in listOf("cliente" to UserRole.CLIENTE, "contador" to UserRole.CONTADOR)) {
            val api = object : AuthApi {
                override suspend fun login(request: LoginRequest) = LoginResponse("token-de-prueba")

                override suspend fun profile(authorization: String): ProfileResponse {
                    assertEquals("Bearer token-de-prueba", authorization)
                    return ProfileResponse("Nombre de prueba", apiRole)
                }
            }

            val result = AuthRepositoryImpl(api).login("prueba@example.com", "ClaveDePrueba")
            assertEquals(UserProfile("Nombre de prueba", domainRole), result.getOrThrow())
        }
    }

    @Test
    fun devuelveErrorCuandoLasCredencialesSonRechazadas() = runBlocking {
        val api = object : AuthApi {
            override suspend fun login(request: LoginRequest): LoginResponse {
                throw HttpException(Response.error<LoginResponse>(401, "".toResponseBody()))
            }

            override suspend fun profile(authorization: String): ProfileResponse =
                error("El perfil no debe consultarse tras un login fallido")
        }

        val result = AuthRepositoryImpl(api).login("prueba@example.com", "ClaveDePrueba")
        assertSame(AppException.Unauthorized, result.exceptionOrNull())
    }
}

package com.upchiapas.ticketscan.features.auth.data.repositories

import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.network.AuthInterceptor
import com.upchiapas.ticketscan.core.network.UnauthorizedInterceptor
import com.upchiapas.ticketscan.core.session.domain.Session
import com.upchiapas.ticketscan.core.session.domain.SessionEvents
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.api.AuthApi
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.LoginRequest
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.LoginResponse
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.ProfileResponse
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.RegisterRequest
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AuthRepositoryImplTest {
    @Test
    fun consultaElPerfilYGuardaLaSesionDeAmbosRoles() = runBlocking {
        for (role in UserRole.entries) {
            val storage = MemoryStorage()
            val api = FakeApi(profileResult = { authorization ->
                assertEquals("Bearer token-de-prueba", authorization)
                ProfileResponse(7, "Nombre de prueba", role.apiValue)
            })

            val result = AuthRepositoryImpl(api, storage).login("prueba@example.com", "ClaveDePrueba")

            assertEquals(UserProfile(7, "Nombre de prueba", role), result.getOrThrow())
            assertEquals(Session("token-de-prueba", 7, "Nombre de prueba", role.apiValue), storage.current())
        }
    }

    @Test
    fun devuelveErrorCuandoLasCredencialesSonRechazadas() = runBlocking {
        val storage = MemoryStorage()
        val api = FakeApi(loginResult = { throw httpError(401) })

        val result = AuthRepositoryImpl(api, storage).login("prueba@example.com", "ClaveDePrueba")

        assertSame(AppException.Unauthorized, result.exceptionOrNull())
        assertNull(storage.current())
    }

    @Test
    fun registraElRolElegidoSinIniciarSesion() = runBlocking {
        val storage = MemoryStorage()
        val api = FakeApi(registerResult = { request ->
            assertEquals("contador", request.role)
            ProfileResponse(7, request.name, request.role)
        })

        val result = AuthRepositoryImpl(api, storage)
            .register("Nombre de prueba", "prueba@example.com", "ClaveDePrueba", UserRole.CONTADOR)

        assertTrue(result.isSuccess)
        assertNull(storage.current())
    }

    @Test
    fun restauraElPerfilGuardadoSiNoHayRed() = runBlocking {
        val storage = MemoryStorage(existing)
        val api = FakeApi(profileResult = { throw IOException("Sin red") })

        val result = AuthRepositoryImpl(api, storage).restoreSession()

        assertEquals(UserProfile(7, "Nombre de prueba", UserRole.CLIENTE), result.getOrThrow())
        assertEquals(existing, storage.current())
    }

    @Test
    fun borraLaSesionCuandoElServidorRechazaElTokenAlRestaurar() = runBlocking {
        val storage = MemoryStorage(existing)
        val api = FakeApi(profileResult = { throw httpError(401) })

        val result = AuthRepositoryImpl(api, storage).restoreSession()

        assertSame(AppException.SessionExpired, result.exceptionOrNull())
        assertNull(storage.current())
    }

    @Test
    fun elCierreDeUnaSesionAnteriorNoBorraLaNueva() = runBlocking {
        val storage = MemoryStorage(existing)
        val repository = AuthRepositoryImpl(FakeApi(), storage)

        assertFalse(repository.logout("otro-token").getOrThrow())
        assertEquals(existing, storage.current())
        assertTrue(repository.logout().getOrThrow())
        assertNull(storage.current())
    }

    @Test
    fun losInterceptoresDistinguenLoginPublicoDePerfilProtegido() = runBlocking {
        val storage = MemoryStorage(existing)
        val events = SessionEvents()
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(storage))
            .addInterceptor(UnauthorizedInterceptor(events))
            .addInterceptor { chain ->
                val request = chain.request()
                val expected = if (request.method == "GET") "Bearer ${existing.token}" else null
                assertEquals(expected, request.header("Authorization"))
                okhttp3.Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(401)
                    .message("Unauthorized")
                    .body("".toResponseBody())
                    .build()
            }
            .build()

        val publicRequest = Request.Builder().url("https://example.com/auth/login").post("".toRequestBody()).build()
        client.newCall(publicRequest).execute().close()
        assertNull(withTimeoutOrNull(50) { events.expired.first() })

        val protectedRequest = Request.Builder().url("https://example.com/users/me").build()
        client.newCall(protectedRequest).execute().close()
        assertEquals(existing.token, withTimeoutOrNull(500) { events.expired.first() })
    }

    private val existing = Session("token-actual", 7, "Nombre de prueba", "cliente")

    private fun httpError(code: Int): HttpException =
        HttpException(Response.error<ProfileResponse>(code, "".toResponseBody()))

    private class FakeApi(
        private val loginResult: (LoginRequest) -> LoginResponse = { LoginResponse("token-de-prueba") },
        private val profileResult: (String?) -> ProfileResponse = { error("Llamada inesperada al perfil") },
        private val registerResult: (RegisterRequest) -> ProfileResponse = { error("Registro inesperado") },
    ) : AuthApi {
        override suspend fun login(request: LoginRequest) = loginResult(request)
        override suspend fun profile(authorization: String?) = profileResult(authorization)
        override suspend fun register(request: RegisterRequest) = registerResult(request)
    }

    private class MemoryStorage(private var session: Session? = null) : SessionStorage {
        override fun current() = session
        override suspend fun restore() = session
        override suspend fun save(session: Session) {
            this.session = session
        }

        override suspend fun clear(expectedToken: String?): Boolean {
            if (expectedToken != null && session?.token != expectedToken) return false
            session = null
            return true
        }
    }
}

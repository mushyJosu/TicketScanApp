package com.upchiapas.ticketscan.core.notifications.data.repositories

import android.util.Log
import com.upchiapas.ticketscan.core.data.networkResult
import com.upchiapas.ticketscan.core.notifications.data.datasources.local.FcmTokenDataSource
import com.upchiapas.ticketscan.core.notifications.data.datasources.remote.api.DeviceApi
import com.upchiapas.ticketscan.core.notifications.data.datasources.remote.models.DeviceRequest
import com.upchiapas.ticketscan.core.notifications.domain.repositories.DeviceRepository
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

@Singleton
class DeviceRepositoryImpl @Inject constructor(
    private val fcm: FcmTokenDataSource,
    private val api: DeviceApi,
    private val sessions: SessionStorage,
) : DeviceRepository {
    private val mutex = Mutex()
    private var registered: Pair<String, Int>? = null
    private var closingToken: String? = null

    override fun configured(): Boolean = fcm.configured()

    override suspend fun register(token: String?): Result<Unit> = networkResult<Unit> {
        if (!configured()) return@networkResult
        val session = sessions.current() ?: return@networkResult
        withTimeoutOrNull(6000) {
            val fcmToken = token ?: fcm.fetchToken()
            mutex.withLock {
                if (closingToken != session.token && sessions.current()?.token == session.token) {
                    val device = api.register(DeviceRequest(fcmToken, "android"), "Bearer ${session.token}")
                    registered = session.token to device.id
                }
            }
        } ?: throw IOException("Tiempo de registro FCM agotado")
    }.onFailure { error ->
        Log.w("TicketScanFCM", "Error al registrar el dispositivo (${error.javaClass.simpleName})")
    }

    override suspend fun unregister(expectedToken: String?): Result<Unit> = networkResult {
        val token = sessions.current()?.token ?: return@networkResult
        if (expectedToken != null && expectedToken != token) return@networkResult
        withTimeoutOrNull(2500) {
            mutex.withLock {
                closingToken = token
                val device = registered?.takeIf { it.first == token } ?: return@withLock
                api.remove(device.second, "Bearer $token")
                registered = null
            }
        } ?: throw IOException("Tiempo de baja FCM agotado")
    }
}

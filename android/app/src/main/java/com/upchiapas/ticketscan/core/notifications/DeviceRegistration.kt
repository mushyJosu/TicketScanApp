package com.upchiapas.ticketscan.core.notifications

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Retrofit
import retrofit2.http.*

@Serializable data class DeviceRequest(@SerialName("fcm_token") val token: String, val platform: String)
@Serializable data class DeviceResponse(val id: Int)

interface DeviceApi {
    @POST("devices") suspend fun register(@Body request: DeviceRequest, @Header("Authorization") bearer: String): DeviceResponse
    @DELETE("devices/{id}") suspend fun remove(@Path("id") id: Int, @Header("Authorization") bearer: String)
}

@Singleton
class DeviceRegistration @Inject constructor(
    @ApplicationContext private val context: Context,
    retrofit: Retrofit,
    private val sessions: SessionStorage,
) {
    private val api = retrofit.create(DeviceApi::class.java)
    private val mutex = Mutex()
    private var registered: Pair<String, Int>? = null
    private var closingToken: String? = null

    fun configured(): Boolean = FirebaseApp.getApps(context).isNotEmpty()

    suspend fun register(token: String? = null) {
        if (!configured()) return
        val session = sessions.current() ?: return
        try {
            withTimeoutOrNull(6000) {
                val fcm = token ?: fetchToken()
                mutex.withLock {
                    if (closingToken != session.token && sessions.current()?.token == session.token) {
                        registered = session.token to api.register(DeviceRequest(fcm, "android"), "Bearer ${session.token}").id
                    }
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // La API y el inicio de sesión siguen disponibles durante una caída de FCM.
        }
    }

    suspend fun unregister(expectedToken: String? = null) {
        val token = sessions.current()?.token ?: return
        if (expectedToken != null && expectedToken != token) return
        try {
            withTimeoutOrNull(2500) {
                mutex.withLock {
                    closingToken = token
                    val device = registered?.takeIf { it.first == token } ?: return@withLock
                    registered = null
                    api.remove(device.second, "Bearer ${token}")
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // La sesión local debe poder cerrarse sin red.
        }
    }

    private suspend fun fetchToken() = suspendCancellableCoroutine<String> { continuation ->
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) continuation.resume(task.result)
            else continuation.resumeWithException(task.exception ?: IllegalStateException("No hay token FCM"))
        }
    }
}

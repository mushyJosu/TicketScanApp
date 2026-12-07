package com.upchiapas.ticketscan.core.notifications.data.datasources.local

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class FcmTokenDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    fun configured(): Boolean = FirebaseApp.getApps(context).isNotEmpty()

    suspend fun fetchToken() = suspendCancellableCoroutine<String> { continuation ->
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) continuation.resume(task.result)
            else continuation.resumeWithException(task.exception ?: IllegalStateException("No hay token FCM"))
        }
    }
}

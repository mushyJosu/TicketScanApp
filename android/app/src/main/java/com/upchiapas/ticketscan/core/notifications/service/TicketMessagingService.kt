package com.upchiapas.ticketscan.core.notifications.service

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.upchiapas.ticketscan.MainActivity
import com.upchiapas.ticketscan.core.notifications.domain.model.NotificationRoute
import com.upchiapas.ticketscan.core.notifications.domain.usescases.RegisterDeviceUseCase
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

@AndroidEntryPoint
class TicketMessagingService : FirebaseMessagingService() {
    @Inject lateinit var registerDevice: RegisterDeviceUseCase
    @Inject lateinit var sessions: SessionStorage

    override fun onNewToken(token: String) {
        runBlocking { registerDevice(token) }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val type = message.data["type"] ?: return
        when (type) {
            NotificationRoute.INVITATION_RECEIVED,
            NotificationRoute.INVITATION_ACCEPTED,
            NotificationRoute.MONTH_REVIEWED -> Unit
            else -> return
        }
        val recipient = message.data["recipient"]?.toIntOrNull() ?: return
        val session = runBlocking {
            withTimeoutOrNull(2000) { runCatching { sessions.current() ?: sessions.restore() }.getOrNull() }
        }
        if (session?.userId != recipient) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val id = (message.messageId ?: type).hashCode()
        NotificationChannels.create(manager)
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra("ticket_type", type)
            .putExtra("ticket_month", message.data["month"])
            .putExtra("ticket_recipient", recipient)
        val click = PendingIntent.getActivity(this, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        manager.notify(id, NotificationCompat.Builder(this, NotificationChannels.ACCOUNT_ACTIVITY)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(message.data["title"] ?: "TicketScanApp")
            .setContentText(message.data["body"])
            .setContentIntent(click)
            .setAutoCancel(true)
            .build())
    }
}

package com.upchiapas.ticketscan.core.notifications.service

import android.app.NotificationChannel
import android.app.NotificationManager

object NotificationChannels {
    const val ACCOUNT_ACTIVITY = "ticketscan"

    fun create(manager: NotificationManager) {
        manager.createNotificationChannel(
            NotificationChannel(ACCOUNT_ACTIVITY, "Vínculos y revisiones", NotificationManager.IMPORTANCE_DEFAULT),
        )
    }
}

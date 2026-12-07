package com.upchiapas.ticketscan

import android.app.Application
import android.app.NotificationManager
import com.upchiapas.ticketscan.core.notifications.service.NotificationChannels
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TicketScanApp : Application() {
    override fun onCreate() {
        super.onCreate()
        getSystemService(NotificationManager::class.java)?.let(NotificationChannels::create)
    }
}

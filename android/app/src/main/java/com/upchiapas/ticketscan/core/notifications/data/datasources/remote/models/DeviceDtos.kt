package com.upchiapas.ticketscan.core.notifications.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceRequest(@SerialName("fcm_token") val token: String, val platform: String)

@Serializable
data class DeviceResponse(val id: Int)

package com.upchiapas.ticketscan.core.notifications.data.datasources.remote.api

import com.upchiapas.ticketscan.core.notifications.data.datasources.remote.models.DeviceRequest
import com.upchiapas.ticketscan.core.notifications.data.datasources.remote.models.DeviceResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface DeviceApi {
    @POST("devices") suspend fun register(@Body request: DeviceRequest, @Header("Authorization") bearer: String): DeviceResponse
    @DELETE("devices/{id}") suspend fun remove(@Path("id") id: Int, @Header("Authorization") bearer: String)
}

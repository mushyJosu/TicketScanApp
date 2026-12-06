package com.upchiapas.ticketscan.features.auth.data.datasources.remote.api

import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.LoginRequest
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.LoginResponse
import com.upchiapas.ticketscan.features.auth.data.datasources.remote.models.ProfileResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("users/me")
    suspend fun profile(@Header("Authorization") authorization: String): ProfileResponse
}

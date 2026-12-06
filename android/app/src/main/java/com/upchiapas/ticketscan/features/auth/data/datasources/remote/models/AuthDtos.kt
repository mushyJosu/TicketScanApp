package com.upchiapas.ticketscan.features.auth.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(val name: String, val email: String, val password: String, val role: String)

@Serializable
data class LoginResponse(@SerialName("access_token") val accessToken: String)

@Serializable
data class ProfileResponse(val id: Int, val name: String, val role: String)

package com.upchiapas.ticketscan.core.notifications.domain.repositories

interface DeviceRepository {
    fun configured(): Boolean
    suspend fun register(token: String?): Result<Unit>
    suspend fun unregister(expectedToken: String?): Result<Unit>
}

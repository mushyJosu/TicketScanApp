package com.upchiapas.ticketscan.core.session.domain

data class Session(
    val token: String,
    val userId: Int,
    val name: String,
    val role: String,
)

interface SessionStorage {
    fun current(): Session?
    suspend fun restore(): Session?
    suspend fun save(session: Session)
    suspend fun clear(expectedToken: String? = null): Boolean
}

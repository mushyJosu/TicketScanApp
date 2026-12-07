package com.upchiapas.ticketscan.features.contact.domain.repositories

interface ContactRepository {
    suspend fun contact(name: String, email: String, message: String): Result<Unit>
}

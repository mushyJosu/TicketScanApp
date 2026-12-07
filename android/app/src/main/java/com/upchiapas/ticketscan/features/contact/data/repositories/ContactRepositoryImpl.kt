package com.upchiapas.ticketscan.features.contact.data.repositories

import com.upchiapas.ticketscan.core.data.networkResult
import com.upchiapas.ticketscan.features.contact.data.datasources.remote.api.ContactApi
import com.upchiapas.ticketscan.features.contact.data.datasources.remote.models.ContactDto
import com.upchiapas.ticketscan.features.contact.domain.repositories.ContactRepository
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(private val api: ContactApi) : ContactRepository {
    override suspend fun contact(name: String, email: String, message: String) =
        networkResult { api.contact(ContactDto(name, email, message)) }
}

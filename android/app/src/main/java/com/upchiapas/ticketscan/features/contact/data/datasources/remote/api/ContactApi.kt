package com.upchiapas.ticketscan.features.contact.data.datasources.remote.api

import com.upchiapas.ticketscan.features.contact.data.datasources.remote.models.ContactDto
import retrofit2.http.Body
import retrofit2.http.POST

interface ContactApi {
    @POST("contact") suspend fun contact(@Body request: ContactDto)
}

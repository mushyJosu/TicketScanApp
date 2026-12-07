package com.upchiapas.ticketscan.features.contact.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class ContactDto(val name: String, val email: String, val message: String)

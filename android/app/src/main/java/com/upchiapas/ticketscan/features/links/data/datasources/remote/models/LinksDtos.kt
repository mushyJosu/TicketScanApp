package com.upchiapas.ticketscan.features.links.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InviteDto(@SerialName("client_email") val email: String)
@Serializable
data class PersonDto(val id: Int, val name: String, val email: String)

package com.upchiapas.ticketscan.features.links.data.datasources.remote.mapper

import com.upchiapas.ticketscan.features.links.data.datasources.remote.models.PersonDto
import com.upchiapas.ticketscan.features.links.domain.entities.LinkPerson

internal fun PersonDto.toDomain() = LinkPerson(id, name, email)

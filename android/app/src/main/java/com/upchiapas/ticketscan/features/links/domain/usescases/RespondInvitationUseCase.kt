package com.upchiapas.ticketscan.features.links.domain.usescases

import com.upchiapas.ticketscan.features.links.domain.repositories.LinksRepository
import javax.inject.Inject

class RespondInvitationUseCase @Inject constructor(private val repository: LinksRepository) {
    suspend operator fun invoke(id: Int, accepted: Boolean) = repository.respond(id, accepted)
}

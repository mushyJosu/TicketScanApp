package com.upchiapas.ticketscan.features.links.domain.usescases

import com.upchiapas.ticketscan.features.links.domain.repositories.LinksRepository
import javax.inject.Inject

class SendInvitationUseCase @Inject constructor(private val repository: LinksRepository) {
    suspend operator fun invoke(email: String) = repository.invite(email.trim())
}

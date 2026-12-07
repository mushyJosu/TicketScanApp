package com.upchiapas.ticketscan.features.contact.domain.usescases

import com.upchiapas.ticketscan.features.contact.domain.repositories.ContactRepository
import javax.inject.Inject

class SendContactMessageUseCase @Inject constructor(private val repository: ContactRepository) {
    suspend operator fun invoke(name: String, email: String, message: String) =
        repository.contact(name.trim(), email.trim(), message.trim())
}

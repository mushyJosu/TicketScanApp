package com.upchiapas.ticketscan.features.auth.domain.usescases

import com.upchiapas.ticketscan.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(expectedToken: String? = null) = repository.logout(expectedToken)
}

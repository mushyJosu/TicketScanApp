package com.upchiapas.ticketscan.features.auth.domain.usescases

import com.upchiapas.ticketscan.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String) = repository.login(email, password)
}

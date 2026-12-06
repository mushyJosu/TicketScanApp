package com.upchiapas.ticketscan.features.auth.domain.usescases

import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import com.upchiapas.ticketscan.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(name: String, email: String, password: String, role: UserRole) =
        repository.register(name, email, password, role)
}

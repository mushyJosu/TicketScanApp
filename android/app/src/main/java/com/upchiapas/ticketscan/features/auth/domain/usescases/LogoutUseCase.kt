package com.upchiapas.ticketscan.features.auth.domain.usescases

import com.upchiapas.ticketscan.features.auth.domain.repositories.AuthRepository
import com.upchiapas.ticketscan.core.notifications.domain.usescases.UnregisterDeviceUseCase
import javax.inject.Inject

class LogoutUseCase @Inject constructor(private val repository: AuthRepository, private val unregisterDevice: UnregisterDeviceUseCase) {
    suspend operator fun invoke(expectedToken: String? = null): Result<Boolean> {
        unregisterDevice(expectedToken)
        return repository.logout(expectedToken)
    }
}

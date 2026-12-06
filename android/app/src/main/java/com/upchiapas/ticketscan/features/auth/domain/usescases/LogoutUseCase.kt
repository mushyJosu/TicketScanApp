package com.upchiapas.ticketscan.features.auth.domain.usescases

import com.upchiapas.ticketscan.features.auth.domain.repositories.AuthRepository
import com.upchiapas.ticketscan.core.notifications.DeviceRegistration
import javax.inject.Inject

class LogoutUseCase @Inject constructor(private val repository: AuthRepository, private val devices: DeviceRegistration) {
    suspend operator fun invoke(expectedToken: String? = null): Result<Boolean> {
        devices.unregister(expectedToken)
        return repository.logout(expectedToken)
    }
}

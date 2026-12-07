package com.upchiapas.ticketscan.core.notifications.domain.usescases

import com.upchiapas.ticketscan.core.notifications.domain.repositories.DeviceRepository
import javax.inject.Inject

class UnregisterDeviceUseCase @Inject constructor(private val repository: DeviceRepository) {
    suspend operator fun invoke(expectedToken: String? = null): Result<Unit> = repository.unregister(expectedToken)
}

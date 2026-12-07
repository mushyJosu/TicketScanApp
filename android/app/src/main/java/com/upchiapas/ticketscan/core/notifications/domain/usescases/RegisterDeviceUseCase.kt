package com.upchiapas.ticketscan.core.notifications.domain.usescases

import com.upchiapas.ticketscan.core.notifications.domain.repositories.DeviceRepository
import javax.inject.Inject

class RegisterDeviceUseCase @Inject constructor(private val repository: DeviceRepository) {
    fun configured(): Boolean = repository.configured()

    suspend operator fun invoke(token: String? = null): Result<Unit> = repository.register(token)
}

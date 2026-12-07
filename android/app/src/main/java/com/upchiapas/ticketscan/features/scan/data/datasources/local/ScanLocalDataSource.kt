package com.upchiapas.ticketscan.features.scan.data.datasources.local

import com.upchiapas.ticketscan.core.hardware.actuator.domain.ActuatorRepository
import com.upchiapas.ticketscan.core.hardware.actuator.domain.model.VibrationPattern
import com.upchiapas.ticketscan.core.hardware.camera.domain.CameraRepository
import com.upchiapas.ticketscan.core.hardware.camera.domain.TicketCapture
import javax.inject.Inject

class ScanLocalDataSource @Inject constructor(
    private val camera: CameraRepository,
    private val actuator: ActuatorRepository,
) {
    suspend fun read(capture: TicketCapture): Result<String> {
        val photo = capture.capture().getOrElse { return Result.failure(it) }
        return try {
            camera.readText(photo)
        } finally {
            photo.delete()
        }
    }

    fun acknowledge(success: Boolean): Result<Unit> = runCatching {
        actuator.vibrate(if (success) VibrationPattern.SUCCESS else VibrationPattern.ERROR)
    }
}

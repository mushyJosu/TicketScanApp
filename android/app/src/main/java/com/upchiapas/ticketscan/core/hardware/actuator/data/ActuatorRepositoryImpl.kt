package com.upchiapas.ticketscan.core.hardware.actuator.data

import com.upchiapas.ticketscan.core.hardware.actuator.domain.ActuatorRepository
import com.upchiapas.ticketscan.core.hardware.actuator.domain.model.VibrationPattern
import javax.inject.Inject

class ActuatorRepositoryImpl @Inject constructor(
    private val vibrator: VibratorDataSource,
) : ActuatorRepository {
    override fun vibrate(pattern: VibrationPattern) = vibrator.vibrate(pattern)
}

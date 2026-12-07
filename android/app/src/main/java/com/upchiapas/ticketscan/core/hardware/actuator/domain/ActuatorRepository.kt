package com.upchiapas.ticketscan.core.hardware.actuator.domain

import com.upchiapas.ticketscan.core.hardware.actuator.domain.model.VibrationPattern

interface ActuatorRepository {
    fun vibrate(pattern: VibrationPattern)
}

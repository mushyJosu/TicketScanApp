package com.upchiapas.ticketscan.core.hardware.actuator.data

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.upchiapas.ticketscan.core.hardware.actuator.domain.model.VibrationPattern
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class VibratorDataSource @Inject constructor(@param:ApplicationContext private val context: Context) {
    @Suppress("DEPRECATION")
    fun vibrate(pattern: VibrationPattern) {
        val vibrator = if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            context.getSystemService(Vibrator::class.java)
        }
        if (vibrator?.hasVibrator() == true) {
            if (pattern == VibrationPattern.SUCCESS) vibrator.vibrate(VibrationEffect.createOneShot(90, VibrationEffect.DEFAULT_AMPLITUDE))
            else vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 70, 70, 70), -1))
        }
    }
}

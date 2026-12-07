package com.upchiapas.ticketscan.core.hardware.flash.data

import androidx.camera.core.Camera
import com.upchiapas.ticketscan.core.hardware.flash.domain.FlashController

internal class CameraXFlashController(private val camera: Camera) : FlashController {
    override val available: Boolean
        get() = camera.cameraInfo.hasFlashUnit()

    override fun setEnabled(enabled: Boolean) {
        if (available) camera.cameraControl.enableTorch(enabled)
    }
}

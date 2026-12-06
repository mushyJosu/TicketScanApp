package com.upchiapas.ticketscan.core.hardware.flash

import androidx.camera.core.Camera

fun Camera.hasTicketFlash(): Boolean = cameraInfo.hasFlashUnit()

fun Camera.setTicketFlash(enabled: Boolean) {
    if (hasTicketFlash()) cameraControl.enableTorch(enabled)
}

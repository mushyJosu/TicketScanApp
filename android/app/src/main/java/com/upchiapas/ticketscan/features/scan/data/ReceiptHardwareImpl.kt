package com.upchiapas.ticketscan.features.scan.data

import com.upchiapas.ticketscan.core.hardware.actuator.ScanFeedback
import com.upchiapas.ticketscan.core.hardware.camera.TicketOcr
import com.upchiapas.ticketscan.core.hardware.lightsensor.LightSensor
import com.upchiapas.ticketscan.features.scan.domain.ReceiptHardware
import java.io.File
import javax.inject.Inject

class ReceiptHardwareImpl @Inject constructor(
    private val ocr: TicketOcr,
    private val feedback: ScanFeedback,
    private val sensor: LightSensor,
) : ReceiptHardware {
    override fun lowLight() = sensor.lowLight()
    override suspend fun read(file: File) = ocr.read(file)
    override fun acknowledge(success: Boolean) = feedback.vibrate(success)
}

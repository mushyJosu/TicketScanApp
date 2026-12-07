package com.upchiapas.ticketscan.features.scan.domain.repositories

import com.upchiapas.ticketscan.core.hardware.camera.domain.TicketCapture

interface ScanRepository {
    suspend fun read(capture: TicketCapture): Result<String>
    fun acknowledge(success: Boolean): Result<Unit>
}

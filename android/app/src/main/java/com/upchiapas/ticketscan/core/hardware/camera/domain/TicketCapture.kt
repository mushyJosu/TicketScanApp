package com.upchiapas.ticketscan.core.hardware.camera.domain

import java.io.File

interface TicketCapture {
    suspend fun capture(): Result<File>
}

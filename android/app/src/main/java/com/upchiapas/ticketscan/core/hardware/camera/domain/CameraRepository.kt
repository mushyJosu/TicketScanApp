package com.upchiapas.ticketscan.core.hardware.camera.domain

import java.io.File

interface CameraRepository {
    suspend fun readText(photo: File): Result<String>
}

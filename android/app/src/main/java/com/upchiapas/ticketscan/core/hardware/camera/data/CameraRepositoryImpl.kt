package com.upchiapas.ticketscan.core.hardware.camera.data

import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.hardware.camera.domain.CameraRepository
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

class CameraRepositoryImpl @Inject constructor(private val ocr: TicketOcr) : CameraRepository {
    override suspend fun readText(photo: File): Result<String> = try {
        Result.success(ocr.read(photo))
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(AppException.ReceiptUnreadable)
    }
}

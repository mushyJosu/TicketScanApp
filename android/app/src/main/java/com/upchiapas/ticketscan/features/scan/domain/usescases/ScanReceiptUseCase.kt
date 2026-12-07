package com.upchiapas.ticketscan.features.scan.domain.usescases

import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.hardware.camera.domain.TicketCapture
import com.upchiapas.ticketscan.features.scan.domain.ReceiptParser
import com.upchiapas.ticketscan.features.scan.domain.entities.ParsedReceipt
import com.upchiapas.ticketscan.features.scan.domain.repositories.ScanRepository
import javax.inject.Inject

class ScanReceiptUseCase @Inject constructor(private val repository: ScanRepository) {
    suspend operator fun invoke(capture: TicketCapture): Result<ParsedReceipt> {
        val text = repository.read(capture).getOrElse { return Result.failure(it) }
        if (text.isBlank()) return Result.failure(AppException.ReceiptNoText)
        val receipt = ReceiptParser.parse(text) ?: return Result.failure(AppException.InvalidReceipt)
        return Result.success(receipt)
    }
}

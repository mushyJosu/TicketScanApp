package com.upchiapas.ticketscan.features.scan.domain

import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

interface ReceiptHardware {
    fun lowLight(): Flow<Boolean>
    suspend fun read(file: File): String
    fun acknowledge(success: Boolean)
}

class ScanReceipt @Inject constructor(private val hardware: ReceiptHardware) {
    suspend operator fun invoke(file: File): ParsedReceipt? = ReceiptParser.parse(hardware.read(file))

    fun lowLight(): Flow<Boolean> = hardware.lowLight()

    fun acknowledge(success: Boolean) = hardware.acknowledge(success)
}

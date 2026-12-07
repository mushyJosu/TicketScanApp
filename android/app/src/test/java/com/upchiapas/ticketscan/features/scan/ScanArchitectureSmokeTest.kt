package com.upchiapas.ticketscan.features.scan
import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.hardware.camera.data.OcrLine
import com.upchiapas.ticketscan.core.hardware.camera.data.arrangeReceiptRows
import com.upchiapas.ticketscan.core.hardware.camera.domain.CameraRepository
import com.upchiapas.ticketscan.core.hardware.camera.domain.TicketCapture
import com.upchiapas.ticketscan.core.hardware.actuator.domain.ActuatorRepository
import com.upchiapas.ticketscan.core.hardware.actuator.domain.model.VibrationPattern
import com.upchiapas.ticketscan.features.scan.data.datasources.local.ScanLocalDataSource
import com.upchiapas.ticketscan.features.scan.data.repositories.ScanRepositoryImpl
import com.upchiapas.ticketscan.features.scan.domain.usescases.ScanReceiptUseCase
import com.upchiapas.ticketscan.features.scan.domain.ReceiptParser
import com.upchiapas.ticketscan.features.scan.domain.usescases.GiveScanFeedbackUseCase
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanArchitectureSmokeTest {
    @Test
    fun removesPhotoAfterParsingAndUsesVibrationPatterns() = runBlocking {
        var capturedText = "TICKET TOTAL 25.00"
        var vibration: VibrationPattern? = null
        val camera = object : CameraRepository {
            override suspend fun readText(photo: File): Result<String> {
                assertTrue(photo.exists())
                return Result.success(capturedText)
            }
        }
        val actuator = object : ActuatorRepository {
            override fun vibrate(pattern: VibrationPattern) { vibration = pattern }
        }
        val repository = ScanRepositoryImpl(ScanLocalDataSource(camera, actuator))
        val scan = ScanReceiptUseCase(repository)
        val feedback = GiveScanFeedbackUseCase(repository)
        val valid = File.createTempFile("ticket-test-", ".jpg")
        val outcome = scan(capturedPhoto(valid))
        assertEquals("25.00", outcome.getOrThrow().amount.toPlainString())
        assertFalse(valid.exists())
        feedback(outcome.isSuccess).getOrThrow()
        assertEquals(VibrationPattern.SUCCESS, vibration)
        capturedText = " "
        val blankPhoto = File.createTempFile("ticket-test-", ".jpg")
        assertEquals(AppException.ReceiptNoText, scan(capturedPhoto(blankPhoto)).exceptionOrNull())
        assertFalse(blankPhoto.exists())

        capturedText = "Texto sin un total"
        val invalid = File.createTempFile("ticket-test-", ".jpg")
        val failed = scan(capturedPhoto(invalid))
        assertTrue(failed.isFailure)
        assertFalse(invalid.exists())
        feedback(failed.isSuccess).getOrThrow()
        assertEquals(VibrationPattern.ERROR, vibration)
    }

    @Test
    fun uneColumnasDelTicketConUnaInclinacionLeve() {
        val labels = listOf("TOTAL", "EFECTIVO", "CAMBIO").mapIndexed { index, text ->
            OcrLine(text, left = 10, centerX = 50, centerY = 100 + 20 * index, height = 14, slope = 0.1)
        }
        val values = listOf("$15.00", "$50.00", "$35.00").mapIndexed { index, text ->
            OcrLine(text, left = 220, centerX = 250, centerY = 120 + 20 * index, height = 14)
        }

        val rows = arrangeReceiptRows(labels + values)
        assertEquals("TOTAL $15.00\nEFECTIVO $50.00\nCAMBIO $35.00", rows)
        assertEquals("15.00", ReceiptParser.parse(rows)?.amount?.toPlainString())
    }

    private fun capturedPhoto(file: File): TicketCapture = object : TicketCapture {
        override suspend fun capture(): Result<File> = Result.success(file)
    }
}

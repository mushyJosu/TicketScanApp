package com.upchiapas.ticketscan.core.hardware.camera.data

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

class TicketOcr @Inject constructor(@param:ApplicationContext private val context: Context) {
    suspend fun read(file: File): String {
        val image = withContext(Dispatchers.IO) { InputImage.fromFilePath(context, Uri.fromFile(file)) }
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try {
            val text = suspendCancellableCoroutine<Text> { continuation ->
                recognizer.process(image).addOnCompleteListener { task ->
                    if (task.isSuccessful) continuation.resume(task.result)
                    else continuation.resumeWithException(task.exception ?: IllegalStateException("OCR no disponible"))
                }
            }
            text.inReadingOrder()
        } finally {
            recognizer.close()
        }
    }
}

private fun Text.inReadingOrder(): String {
    val lines = textBlocks.flatMap { it.lines }
    val positioned = lines.mapNotNull { line ->
        val box = line.boundingBox ?: return@mapNotNull null
        val points = line.cornerPoints
        val slope = if (points != null && points.size >= 2 && points[1].x - points[0].x >= box.height() * 2) {
            (points[1].y - points[0].y).toDouble() / (points[1].x - points[0].x)
        } else {
            null
        }
        OcrLine(line.text, box.left, box.centerX(), box.centerY(), box.height(), slope)
    }
    return if (positioned.isEmpty() || positioned.size != lines.size) text else arrangeReceiptRows(positioned)
}

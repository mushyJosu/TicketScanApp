package com.upchiapas.ticketscan.core.hardware.camera

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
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
        return suspendCancellableCoroutine { continuation ->
            recognizer.process(image).addOnCompleteListener { task ->
                recognizer.close()
                if (task.isSuccessful) continuation.resume(task.result.text)
                else continuation.resumeWithException(task.exception ?: IllegalStateException("OCR no disponible"))
            }
        }
    }
}

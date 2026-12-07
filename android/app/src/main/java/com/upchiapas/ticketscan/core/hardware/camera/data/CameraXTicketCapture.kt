package com.upchiapas.ticketscan.core.hardware.camera.data

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.core.content.ContextCompat
import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.hardware.camera.domain.TicketCapture
import java.io.File
import java.io.IOException
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

internal class CameraXTicketCapture(
    private val context: Context,
    private val imageCapture: ImageCapture,
) : TicketCapture {
    override suspend fun capture(): Result<File> = suspendCancellableCoroutine { continuation ->
        val file = try {
            File.createTempFile("ticket-", ".jpg", context.cacheDir)
        } catch (_: IOException) {
            continuation.resume(Result.failure(AppException.ReceiptCaptureFailed))
            return@suspendCancellableCoroutine
        }

        try {
            imageCapture.takePicture(
                ImageCapture.OutputFileOptions.Builder(file).build(),
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        continuation.resume(Result.success(file)) { _, _, _ -> file.delete() }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        file.delete()
                        continuation.resume(Result.failure(AppException.ReceiptCaptureFailed))
                    }
                },
            )
        } catch (_: RuntimeException) {
            file.delete()
            continuation.resume(Result.failure(AppException.ReceiptCaptureFailed))
        }
    }
}

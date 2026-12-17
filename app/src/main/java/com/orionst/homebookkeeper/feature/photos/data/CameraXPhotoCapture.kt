package com.orionst.homebookkeeper.feature.photos.data

import android.content.Context
import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.core.content.ContextCompat
import com.orionst.homebookkeeper.feature.photos.domain.PhotoCapture
import java.io.File
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

internal class CameraXPhotoCapture(
    private val context: Context,
    private val camera: ImageCapture,
) : PhotoCapture {
    override suspend fun capture(flash: Boolean): String = suspendCancellableCoroutine { result ->
        camera.flashMode = if (flash) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
        val directory = File(context.filesDir, "book_photos").apply {
            mkdirs()
        }
        val file = File(directory, "photo_${UUID.randomUUID()}.jpg")
        val output = ImageCapture.OutputFileOptions.Builder(file).build()
        val executor = ContextCompat.getMainExecutor(context)
        camera.takePicture(
            output,
            executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    result.resume(Uri.fromFile(file).toString())
                }

                override fun onError(exception: ImageCaptureException) {
                    result.resumeWithException(exception)
                }
            },
        )
    }
}

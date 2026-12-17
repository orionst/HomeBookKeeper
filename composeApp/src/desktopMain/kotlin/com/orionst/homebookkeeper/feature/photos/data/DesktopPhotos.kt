package com.orionst.homebookkeeper.feature.photos.data

import com.orionst.homebookkeeper.feature.photos.domain.DesktopPhotoSource
import java.io.File
import javax.imageio.ImageIO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import nu.pattern.OpenCV
import org.opencv.core.Mat
import org.opencv.core.MatOfByte
import org.opencv.imgcodecs.Imgcodecs
import org.opencv.videoio.VideoCapture

internal object DesktopPhotos : DesktopPhotoSource {
    override suspend fun saveFrame(bytes: ByteArray): String = withContext(Dispatchers.IO) {
        val file = File.createTempFile("book-", ".jpg")
        file.deleteOnExit()
        file.writeBytes(bytes)
        file.toPath().toUri().toString()
    }

    override suspend fun readableImage(uri: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
                ImageIO.read(File(java.net.URI(uri))) != null
            }
            .getOrDefault(false)
    }

    override suspend fun streamCamera(device: Int, onFrame: (ByteArray) -> Unit) =
        withContext(Dispatchers.IO) {
            OpenCV.loadLocally()
            val camera = VideoCapture()
            val image = Mat()
            val buffer = MatOfByte()
            try {
                check(camera.open(device))
                while (isActive) {
                    check(camera.read(image) && Imgcodecs.imencode(".jpg", image, buffer))
                    onFrame(buffer.toArray())
                    delay(66)
                }
            } finally {
                camera.release()
                image.release()
                buffer.release()
            }
        }
}

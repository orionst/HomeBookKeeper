package com.orionst.homebookkeeper.feature.photos.domain

internal fun interface PhotoCapture {
    suspend fun capture(flash: Boolean): String
}

internal class CapturePhotoUseCase(private val camera: PhotoCapture) {
    suspend operator fun invoke(flash: Boolean): String = camera.capture(flash).also {
        require(it.isNotBlank())
    }
}

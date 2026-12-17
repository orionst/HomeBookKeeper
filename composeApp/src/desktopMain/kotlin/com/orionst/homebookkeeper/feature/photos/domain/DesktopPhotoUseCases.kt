package com.orionst.homebookkeeper.feature.photos.domain

internal interface DesktopPhotoSource {
    suspend fun streamCamera(device: Int, onFrame: (ByteArray) -> Unit)

    suspend fun saveFrame(bytes: ByteArray): String

    suspend fun readableImage(uri: String): Boolean
}

internal class DesktopPhotoUseCases(private val photos: DesktopPhotoSource) {
    suspend fun preview(device: Int, onFrame: (ByteArray) -> Unit) =
        photos.streamCamera(device, onFrame)

    suspend fun capture(frame: ByteArray): String {
        require(frame.isNotEmpty())
        return photos.saveFrame(frame)
    }

    suspend fun selectImage(uri: String): String? = uri.takeIf {
        photos.readableImage(it)
    }
}

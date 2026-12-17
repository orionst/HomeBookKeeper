package com.orionst.homebookkeeper.feature.photos.domain

import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

class ResolvePhotoUriUseCase(private val photos: PhotoRepository) {
    suspend operator fun invoke(reference: String): String? {
        while (true) {
            try {
                return photos.displayUri(reference)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                delay(30.seconds)
            }
        }
    }
}

package com.orionst.homebookkeeper.feature.photos.data

import com.orionst.homebookkeeper.feature.photos.domain.PhotoRepository

internal object LocalPhotoRepository : PhotoRepository {
    override suspend fun displayUri(reference: String): String = reference
}

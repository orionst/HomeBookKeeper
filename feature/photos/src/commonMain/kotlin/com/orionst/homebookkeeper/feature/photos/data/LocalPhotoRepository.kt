package com.orionst.homebookkeeper.feature.photos.data

import com.orionst.homebookkeeper.feature.photos.domain.PhotoRepository

object LocalPhotoRepository : PhotoRepository {
    override suspend fun displayUri(reference: String): String = reference
}

package com.orionst.homebookkeeper.feature.photos.domain

fun interface PhotoRepository {
    suspend fun displayUri(reference: String): String?
}

fun interface PhotoImporter {
    suspend fun importPhoto(source: String): String
}

internal val photoIdPattern = Regex("[a-f0-9]{64}")

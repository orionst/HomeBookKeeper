package com.orionst.homebookkeeper.feature.photos.domain

fun interface PhotoRepository {
    suspend fun displayUri(reference: String): String?
}

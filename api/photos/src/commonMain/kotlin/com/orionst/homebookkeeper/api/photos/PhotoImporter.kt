package com.orionst.homebookkeeper.api.photos

fun interface PhotoImporter {
    suspend fun importPhoto(source: String): String
}

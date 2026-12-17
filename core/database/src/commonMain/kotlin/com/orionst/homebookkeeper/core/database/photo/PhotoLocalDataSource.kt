package com.orionst.homebookkeeper.core.database.photo

interface PhotoLocalDataSource {
    suspend fun save(photo: PhotoRecord)

    suspend fun photo(id: String): PhotoRecord?
}

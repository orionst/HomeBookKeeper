package com.orionst.homebookkeeper.core.database.photo

internal class RoomPhotoLocalDataSource(private val dao: PhotoDao) : PhotoLocalDataSource {
    override suspend fun save(photo: PhotoRecord) = dao.save(
        PhotoEntity(
            hash = photo.hash,
            original = photo.original,
            uploaded = photo.uploaded,
        )
    )

    override suspend fun photo(id: String) = dao.photo(id)?.let {
        PhotoRecord(hash = it.hash, original = it.original, uploaded = it.uploaded)
    }
}

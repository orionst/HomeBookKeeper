package com.orionst.homebookkeeper.feature.photos.data

import com.orionst.homebookkeeper.core.database.photo.PhotoLocalDataSource
import com.orionst.homebookkeeper.core.database.photo.PhotoRecord
import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.feature.photos.domain.PhotoImporter
import com.orionst.homebookkeeper.feature.photos.domain.PhotoRepository
import com.orionst.homebookkeeper.feature.photos.domain.photoIdPattern
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.ByteString.Companion.toByteString
import okio.FileSystem
import okio.Path

const val MAX_PHOTO_BYTES = 700 * 1024
const val MAX_EDGE = 1600
const val JPEG_QUALITY = 82

interface PhotoFiles : PhotoImporter {
    val cache: Path

    fun uri(path: Path): String

    fun compress(uri: String): ByteArray
}

internal class Photos(
    private val files: PhotoFiles,
    private val directory: Path,
    private val local: PhotoLocalDataSource,
    private val remote: PhotoRemoteDataSource,
) : PhotoRepository, PhotoImporter {
    private val lock = Mutex()
    private val disk = FileSystem.SYSTEM

    private fun cache(id: String, bytes: ByteArray) {
        if (bytes.size > MAX_PHOTO_BYTES || bytes.toByteString().sha256().hex() != id) {
            throw LibraryFailure(Problem.Storage)
        }

        disk.createDirectories(directory)
        val temporary = directory / "$id.part"
        disk.write(temporary) {
            write(bytes)
        }
        disk.atomicMove(temporary, directory / id)
    }

    override suspend fun importPhoto(source: String): String = withContext(Dispatchers.IO) {
        if (!photoIdPattern.matches(source)) {
            val original = files.importPhoto(source)
            val data = files.compress(original)
            val id = data.toByteString().sha256().hex()

            lock.withLock {
                cache(id, data)
                local.save(PhotoRecord(id, original, local.photo(id)?.uploaded == true))
            }
            id
        } else {
            source
        }
    }

    suspend fun upload(id: String) {
        require(photoIdPattern.matches(id))
        // Only locally imported photos need uploading.
        val photo = local.photo(id)

        if (photo != null && !photo.uploaded) {
            val bytes = disk.read(directory / id) {
                readByteArray()
            }
            remote.store(id, bytes)
            local.save(photo.copy(uploaded = true))
        }
    }

    override suspend fun displayUri(reference: String): String? = withContext(Dispatchers.IO) {
        if (photoIdPattern.matches(reference)) {
            val file = directory / reference
            if (!disk.exists(file)) {
                val bytes = remote.load(reference)
                lock.withLock {
                    if (!disk.exists(file)) {
                        cache(reference, bytes)
                        local.save(PhotoRecord(reference, null, true))
                    }
                }
            }
            files.uri(file)
        } else {
            reference
        }
    }
}

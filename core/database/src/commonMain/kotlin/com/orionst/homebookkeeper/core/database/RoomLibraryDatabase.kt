package com.orionst.homebookkeeper.core.database

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import com.orionst.homebookkeeper.core.database.book.RoomBookLocalDataSource
import com.orionst.homebookkeeper.core.database.photo.RoomPhotoLocalDataSource
import com.orionst.homebookkeeper.core.database.sync.RoomSyncLocalDataSource

internal class RoomLibraryDatabase(private val database: AppDatabase) : LibraryDatabase {
    override val books = RoomBookLocalDataSource(database.bookDao())
    override val sync = RoomSyncLocalDataSource(database.syncDao())
    override val photos = RoomPhotoLocalDataSource(database.photoDao())
    override val family = database.familyDao()

    override suspend fun <R> transaction(block: suspend () -> R): R =
        database.useWriterConnection { transactor ->
            transactor.immediateTransaction {
                block()
            }
        }

    override fun close() = database.close()
}

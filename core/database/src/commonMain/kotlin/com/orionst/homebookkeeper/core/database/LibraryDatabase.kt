package com.orionst.homebookkeeper.core.database

import com.orionst.homebookkeeper.core.database.book.BookLocalDataSource
import com.orionst.homebookkeeper.core.database.family.FamilyLocalDataSource
import com.orionst.homebookkeeper.core.database.photo.PhotoLocalDataSource
import com.orionst.homebookkeeper.core.database.sync.SyncLocalDataSource

interface LibraryDatabase : AutoCloseable {
    val books: BookLocalDataSource
    val sync: SyncLocalDataSource
    val photos: PhotoLocalDataSource
    val family: FamilyLocalDataSource

    suspend fun <R> transaction(block: suspend () -> R): R
}

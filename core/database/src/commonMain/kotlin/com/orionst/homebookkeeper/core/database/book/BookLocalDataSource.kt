package com.orionst.homebookkeeper.core.database.book

import kotlinx.coroutines.flow.Flow

interface BookLocalDataSource {
    fun observeBooks(): Flow<List<BookRecord>>

    suspend fun book(id: String): BookRecord?

    suspend fun save(book: BookRecord)

    suspend fun delete(id: String)
}

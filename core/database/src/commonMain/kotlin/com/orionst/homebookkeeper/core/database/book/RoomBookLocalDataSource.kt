package com.orionst.homebookkeeper.core.database.book

import com.orionst.homebookkeeper.core.database.Converters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomBookLocalDataSource(private val dao: BookDao) : BookLocalDataSource {
    private val converters = Converters()

    override fun observeBooks(): Flow<List<BookRecord>> = dao.observeBooks().map { books ->
        books.map {
            it.toRecord()
        }
    }

    override suspend fun book(id: String) = dao.book(id)?.toRecord()

    override suspend fun save(book: BookRecord) = dao.save(book.toEntity())

    override suspend fun delete(id: String) = dao.delete(id)

    private fun BookEntity.toRecord() = BookRecord(
        id = id,
        title = title,
        description = description,
        photoUrls = converters.fromStringToList(photoUrlsJson),
        cabinet = cabinet,
        shelf = shelf,
        row = row,
        createdAt = createdAt,
        isSynced = isSynced,
    )

    private fun BookRecord.toEntity() = BookEntity(
        id = id,
        title = title,
        description = description,
        photoUrlsJson = converters.fromListToString(photoUrls),
        cabinet = cabinet,
        shelf = shelf,
        row = row,
        createdAt = createdAt,
        isSynced = isSynced,
    )
}

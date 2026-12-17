package com.orionst.homebookkeeper.feature.books.data.local

import com.orionst.homebookkeeper.core.database.book.BookRecord
import com.orionst.homebookkeeper.feature.books.domain.model.Book

internal fun BookRecord.toDomain() = Book(
    id = id,
    title = title,
    description = description,
    photoUrls = photoUrls,
    cabinet = cabinet,
    shelf = shelf,
    row = row,
    createdAt = createdAt,
)

internal fun Book.toRecord(isSynced: Boolean = false) = BookRecord(
    id = id,
    title = title,
    description = description,
    photoUrls = photoUrls,
    cabinet = cabinet,
    shelf = shelf,
    row = row,
    createdAt = createdAt,
    isSynced = isSynced,
)

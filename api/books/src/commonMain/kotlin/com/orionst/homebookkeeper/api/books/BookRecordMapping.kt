package com.orionst.homebookkeeper.api.books

import com.orionst.homebookkeeper.core.database.book.BookRecord

fun BookRecord.toDomain() = Book(
    id = id,
    title = title,
    description = description,
    photoUrls = photoUrls,
    cabinet = cabinet,
    shelf = shelf,
    row = row,
    createdAt = createdAt,
)

fun Book.toRecord(isSynced: Boolean = false) = BookRecord(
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

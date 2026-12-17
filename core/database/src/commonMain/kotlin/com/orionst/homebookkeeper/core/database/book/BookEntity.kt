package com.orionst.homebookkeeper.core.database.book

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
internal data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val photoUrlsJson: String,
    val cabinet: String,
    val shelf: String,
    val row: String,
    val createdAt: Long,
    val isSynced: Boolean = false,
)

package com.orionst.homebookkeeper.core.database.book

data class BookRecord(
    val id: String,
    val title: String,
    val description: String,
    val photoUrls: List<String>,
    val cabinet: String,
    val shelf: String,
    val row: String,
    val createdAt: Long,
    val isSynced: Boolean = false,
)

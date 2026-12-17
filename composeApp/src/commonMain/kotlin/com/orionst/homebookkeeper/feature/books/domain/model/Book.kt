package com.orionst.homebookkeeper.feature.books.domain.model

import kotlin.uuid.Uuid

data class Book(
    val id: String = Uuid.random().toString(),
    val title: String,
    val description: String = "",
    val photoUrls: List<String> = emptyList(),
    val cabinet: String = "",
    val shelf: String = "",
    val row: String = "",
    val createdAt: Long = kotlin.time.Clock.System.now().toEpochMilliseconds(),
) {
    val location: Location
        get() = Location(cabinet = cabinet, shelf = shelf, row = row)
}

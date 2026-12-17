package com.orionst.homebookkeeper.feature.books.domain.model

data class Location(
    val cabinet: String = "",
    val shelf: String = "",
    val row: String = "",
) {
    val isSpecified: Boolean
        get() = cabinet.isNotBlank() || shelf.isNotBlank() || row.isNotBlank()
}

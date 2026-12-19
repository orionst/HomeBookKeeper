package com.orionst.homebookkeeper.api.books

data class Location(
    val cabinet: String = "",
    val shelf: String = "",
    val row: String = "",
) {
    val isSpecified: Boolean
        get() = cabinet.isNotBlank() || shelf.isNotBlank() || row.isNotBlank()
}

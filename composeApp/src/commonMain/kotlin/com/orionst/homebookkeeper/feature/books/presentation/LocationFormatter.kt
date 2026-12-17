package com.orionst.homebookkeeper.feature.books.presentation

import com.orionst.homebookkeeper.feature.books.domain.model.Location

fun Location.formatDisplayString(
    cabinetLabel: String = "Cabinet",
    shelfLabel: String = "Shelf",
    rowLabel: String = "Row",
    unspecifiedLabel: String = "Unspecified",
): String {
    val parts = mutableListOf<String>()
    if (cabinet.isNotBlank()) parts.add("$cabinetLabel: $cabinet")
    if (shelf.isNotBlank()) parts.add("$shelfLabel: $shelf")
    if (row.isNotBlank()) parts.add("$rowLabel: $row")
    return if (parts.isNotEmpty()) parts.joinToString(", ") else unspecifiedLabel
}

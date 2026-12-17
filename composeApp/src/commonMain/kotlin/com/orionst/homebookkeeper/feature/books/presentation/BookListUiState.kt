package com.orionst.homebookkeeper.feature.books.presentation

import com.orionst.homebookkeeper.feature.books.domain.model.Book

data class BookListUiState(
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedCabinet: String? = null,
    val selectedShelf: String? = null,
    val selectedRow: String? = null,
    val availableCabinets: List<String> = emptyList(),
    val availableShelves: List<String> = emptyList(),
    val availableRows: List<String> = emptyList(),
) {
    val hasLocationFilters: Boolean
        get() = !selectedCabinet.isNullOrBlank() ||
            !selectedShelf.isNullOrBlank() ||
            !selectedRow.isNullOrBlank()

    val isFilterActive: Boolean
        get() = searchQuery.isNotBlank() || hasLocationFilters
}

package com.orionst.homebookkeeper.feature.books.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orionst.homebookkeeper.feature.books.domain.usecase.ObserveBooksUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.SearchFilters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class BookListViewModel(observeBooks: ObserveBooksUseCase) : ViewModel() {
    private val filters = MutableStateFlow(SearchFilters())

    val uiState = observeBooks(filters)
        .map { catalog ->
            val (filteredBooks, filters, cabinets, shelves, rows) = catalog
            BookListUiState(
                books = filteredBooks,
                isLoading = false,
                searchQuery = filters.query,
                selectedCabinet = filters.cabinet,
                selectedShelf = filters.shelf,
                selectedRow = filters.row,
                availableCabinets = cabinets,
                availableShelves = shelves,
                availableRows = rows,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BookListUiState(isLoading = true),
        )

    fun onSearchQueryChange(query: String) = filters.update {
        it.copy(query = query)
    }

    fun onCabinetFilterChange(cabinet: String?) = filters.update {
        it.copy(cabinet = cabinet?.takeIf(String::isNotBlank))
    }

    fun onShelfFilterChange(shelf: String?) = filters.update {
        it.copy(shelf = shelf?.takeIf(String::isNotBlank))
    }

    fun onRowFilterChange(row: String?) = filters.update {
        it.copy(row = row?.takeIf(String::isNotBlank))
    }

    fun onClearLocationFilters() {
        filters.update {
            it.copy(cabinet = null, shelf = null, row = null)
        }
    }

    fun onClearFilters() {
        filters.value = SearchFilters()
    }
}

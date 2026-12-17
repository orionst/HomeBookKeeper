package com.orionst.homebookkeeper.feature.books.domain.usecase

import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.books.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class SearchFilters(
    val query: String = "",
    val cabinet: String? = null,
    val shelf: String? = null,
    val row: String? = null,
)

data class Catalog(
    val books: List<Book>,
    val filters: SearchFilters,
    val cabinets: List<String>,
    val shelves: List<String>,
    val rows: List<String>,
)

class ObserveBooksUseCase(private val repository: BookRepository) {
    operator fun invoke(search: Flow<SearchFilters>): Flow<Catalog> =
        combine(repository.getBooks(), search) { books, filters ->
            val query = filters.query.trim()
            val filteredBooks = books.filter { book ->
                val matchesQuery = query.isEmpty() ||
                    book.title.contains(query, ignoreCase = true) ||
                    book.description.contains(query, ignoreCase = true) ||
                    book.cabinet.contains(query, ignoreCase = true) ||
                    book.shelf.contains(query, ignoreCase = true) ||
                    book.row.contains(query, ignoreCase = true)

                val matchesCabinet = filters.cabinet.isNullOrBlank() ||
                    book.cabinet.equals(filters.cabinet, ignoreCase = true)
                val matchesShelf = filters.shelf.isNullOrBlank() ||
                    book.shelf.equals(filters.shelf, ignoreCase = true)
                val matchesRow =
                    filters.row.isNullOrBlank() || book.row.equals(filters.row, ignoreCase = true)

                matchesQuery && matchesCabinet && matchesShelf && matchesRow
            }

            val cabinets = books
                .map {
                    it.cabinet
                }
                .filter {
                    it.isNotBlank()
                }
                .distinct()
                .sorted()
            val shelves = books
                .map {
                    it.shelf
                }
                .filter {
                    it.isNotBlank()
                }
                .distinct()
                .sorted()
            val rows = books
                .map {
                    it.row
                }
                .filter {
                    it.isNotBlank()
                }
                .distinct()
                .sorted()

            Catalog(filteredBooks, filters, cabinets, shelves, rows)
        }
}

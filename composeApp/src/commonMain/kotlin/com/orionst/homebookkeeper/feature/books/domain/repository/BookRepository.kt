package com.orionst.homebookkeeper.feature.books.domain.repository

import com.orionst.homebookkeeper.feature.books.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun getBooks(): Flow<List<Book>>

    suspend fun getBookById(id: String): Book?

    suspend fun saveBook(book: Book, original: Book? = null): Book

    suspend fun deleteBook(id: String, original: Book? = null)
}

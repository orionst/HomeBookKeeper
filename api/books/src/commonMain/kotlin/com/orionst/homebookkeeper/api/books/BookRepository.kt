package com.orionst.homebookkeeper.api.books

import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun getBooks(): Flow<List<Book>>

    suspend fun getBookById(id: String): Book?

    suspend fun saveBook(book: Book, original: Book? = null): Book

    suspend fun deleteBook(id: String, original: Book? = null)
}

package com.orionst.homebookkeeper.feature.books.domain.usecase

import com.orionst.homebookkeeper.api.books.Book
import com.orionst.homebookkeeper.api.books.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeBookRepository : BookRepository {
    val savedBooks = mutableMapOf<String, Book>()

    override fun getBooks(): Flow<List<Book>> = flowOf(savedBooks.values.toList())

    override suspend fun getBookById(id: String): Book? = savedBooks[id]

    override suspend fun saveBook(book: Book, original: Book?): Book {
        savedBooks[book.id] = book
        return book
    }

    override suspend fun deleteBook(id: String, original: Book?) {
        savedBooks.remove(id)
    }
}

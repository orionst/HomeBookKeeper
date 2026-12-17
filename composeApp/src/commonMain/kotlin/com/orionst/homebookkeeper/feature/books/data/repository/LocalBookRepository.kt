package com.orionst.homebookkeeper.feature.books.data.repository

import com.orionst.homebookkeeper.core.database.book.BookLocalDataSource
import com.orionst.homebookkeeper.feature.books.data.local.toDomain
import com.orionst.homebookkeeper.feature.books.data.local.toRecord
import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.books.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalBookRepository(private val books: BookLocalDataSource) : BookRepository {

    override fun getBooks(): Flow<List<Book>> {
        return books.observeBooks().map { list ->
            list.map {
                it.toDomain()
            }
        }
    }

    override suspend fun getBookById(id: String): Book? {
        return books.book(id)?.toDomain()
    }

    override suspend fun saveBook(book: Book, original: Book?): Book {
        books.save(book.toRecord())
        return book
    }

    override suspend fun deleteBook(id: String, original: Book?) {
        books.delete(id)
    }
}

package com.orionst.homebookkeeper.feature.books.domain.usecase

import com.orionst.homebookkeeper.api.books.Book
import com.orionst.homebookkeeper.api.books.BookRepository

class DeleteBookUseCase(private val books: BookRepository) {
    suspend operator fun invoke(original: Book) {
        books.deleteBook(original.id, original)
    }
}

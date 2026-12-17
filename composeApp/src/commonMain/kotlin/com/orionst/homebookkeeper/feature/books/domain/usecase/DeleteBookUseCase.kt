package com.orionst.homebookkeeper.feature.books.domain.usecase

import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.books.domain.repository.BookRepository

class DeleteBookUseCase(private val books: BookRepository) {
    suspend operator fun invoke(original: Book) {
        books.deleteBook(original.id, original)
    }
}

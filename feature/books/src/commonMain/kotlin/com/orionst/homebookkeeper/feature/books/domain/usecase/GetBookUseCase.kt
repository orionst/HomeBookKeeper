package com.orionst.homebookkeeper.feature.books.domain.usecase

import com.orionst.homebookkeeper.api.books.Book
import com.orionst.homebookkeeper.api.books.BookRepository

class GetBookUseCase(private val books: BookRepository) {
    suspend operator fun invoke(id: String): Book? = books.getBookById(id)
}

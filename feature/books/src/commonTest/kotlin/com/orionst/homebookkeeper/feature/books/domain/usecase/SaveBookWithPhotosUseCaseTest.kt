package com.orionst.homebookkeeper.feature.books.domain.usecase

import com.orionst.homebookkeeper.api.books.Book
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class SaveBookWithPhotosUseCaseTest {

    @Test
    fun `test SaveBookWithPhotosUseCase imports photos and saves book`() = runTest {
        val fakeRepository = FakeBookRepository()
        val useCase = SaveBookWithPhotosUseCase(fakeRepository) {
            "imported_$it"
        }

        val book = Book(
            id = "b1",
            title = "Design Patterns",
            photoUrls = listOf("http://existing.com/photo.jpg"),
        )
        val newPhotoUris = listOf("file:///local/photo1.jpg", "file:///local/photo2.jpg")

        val result = useCase(book, newPhotoUris)

        assertTrue(result.isSuccess)
        val savedBook = fakeRepository.savedBooks.getValue("b1")
        assertEquals("Design Patterns", savedBook.title)
        assertEquals(3, savedBook.photoUrls.size)
        assertTrue(savedBook.photoUrls.contains("http://existing.com/photo.jpg"))
        assertTrue(savedBook.photoUrls.contains("imported_file:///local/photo1.jpg"))
    }
}

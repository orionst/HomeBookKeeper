package com.orionst.homebookkeeper.feature.books.domain.usecase

import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.books.domain.repository.BookRepository
import com.orionst.homebookkeeper.feature.scanner.domain.BookTextRecognizer
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizeBookCoverUseCase
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizedTextResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class UseCasesTest {

    @Test
    fun `test RecognizeBookCoverUseCase returns success when recognizer succeeds`() = runTest {
        val fakeRecognizer = FakeBookTextRecognizer(
            resultToReturn = RecognizedTextResult(
                rawText = "Clean Code\nRobert C. Martin",
                candidateTitle = "Clean Code",
                candidateDescription = "Robert C. Martin",
            )
        )
        val useCase = RecognizeBookCoverUseCase(fakeRecognizer)

        val result = useCase("file:///test/path.jpg")

        assertTrue(result.isSuccess)
        val recognized = result.getOrNull()
        assertEquals("Clean Code", recognized?.candidateTitle)
        assertEquals("Robert C. Martin", recognized?.candidateDescription)
    }

    @Test
    fun `test RecognizeBookCoverUseCase returns failure when recognizer throws`() = runTest {
        val fakeRecognizer = FakeBookTextRecognizer(shouldThrow = true)
        val useCase = RecognizeBookCoverUseCase(fakeRecognizer)

        val result = useCase("file:///test/path.jpg")

        assertTrue(result.isFailure)
    }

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

class FakeBookTextRecognizer(
    private val resultToReturn: RecognizedTextResult = RecognizedTextResult(),
    private val shouldThrow: Boolean = false,
) : BookTextRecognizer {

    override suspend fun recognizeTextFromUriString(uriString: String): RecognizedTextResult {
        if (shouldThrow) throw RuntimeException("Scanning failed")
        return resultToReturn
    }
}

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

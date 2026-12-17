package com.orionst.homebookkeeper.data

import com.orionst.homebookkeeper.core.database.book.BookLocalDataSource
import com.orionst.homebookkeeper.core.database.book.BookRecord
import com.orionst.homebookkeeper.feature.books.data.local.toDomain
import com.orionst.homebookkeeper.feature.books.data.local.toRecord
import com.orionst.homebookkeeper.feature.books.data.repository.LocalBookRepository
import com.orionst.homebookkeeper.feature.books.domain.model.Book
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class DataLayerUnitTest {

    @Test
    fun `test Book to BookRecord mapping`() {
        val book = Book(
            id = "b123",
            title = "The Master and Margarita",
            description = "Mikhail Bulgakov novel",
            photoUrls = listOf("http://example.com/p1.jpg", "http://example.com/p2.jpg"),
            cabinet = "Cabinet Main",
            shelf = "Shelf 1",
            row = "Row Front",
        )

        val record = book.toRecord(isSynced = true)
        assertEquals("b123", record.id)
        assertEquals("The Master and Margarita", record.title)
        assertEquals("Cabinet Main", record.cabinet)
        assertTrue(record.isSynced)
        assertEquals(book.photoUrls, record.photoUrls)

        val domainBook = record.toDomain()
        assertEquals(book.id, domainBook.id)
        assertEquals(book.title, domainBook.title)
        assertEquals(book.description, domainBook.description)
        assertEquals(2, domainBook.photoUrls.size)
        assertEquals("Cabinet Main", domainBook.cabinet)
    }

    @Test
    fun `test FakeBookLocalDataSource with Repository logic`() = runTest {
        val repository = LocalBookRepository(FakeBookLocalDataSource())

        val book1 =
            Book(id = "1", title = "Kotlin in Action", cabinet = "C1", shelf = "S1", row = "R1")
        val book2 =
            Book(id = "2", title = "Effective Java", cabinet = "C1", shelf = "S2", row = "R1")

        repository.saveBook(book1)
        repository.saveBook(book2)

        val books = repository.getBooks().first()

        assertEquals(2, books.size)

        val found = repository.getBookById("1")
        assertNotNull(found)
        assertEquals("Kotlin in Action", found.title)
    }
}

class FakeBookLocalDataSource : BookLocalDataSource {
    private val booksMap = mutableMapOf<String, BookRecord>()
    private val stateFlow = MutableStateFlow<List<BookRecord>>(emptyList())

    private fun updateState() {
        stateFlow.value = booksMap.values.sortedByDescending {
            it.createdAt
        }
    }

    override fun observeBooks(): Flow<List<BookRecord>> = stateFlow

    override suspend fun book(id: String): BookRecord? = booksMap[id]

    override suspend fun save(book: BookRecord) {
        booksMap[book.id] = book
        updateState()
    }

    override suspend fun delete(id: String) {
        booksMap.remove(id)
        updateState()
    }
}

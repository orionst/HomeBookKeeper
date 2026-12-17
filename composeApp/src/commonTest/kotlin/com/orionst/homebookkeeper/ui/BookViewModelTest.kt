package com.orionst.homebookkeeper.ui

import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.books.domain.repository.BookRepository
import com.orionst.homebookkeeper.feature.books.domain.usecase.DeleteBookUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.GetBookUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.ObserveBooksUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.SaveBookWithPhotosUseCase
import com.orionst.homebookkeeper.feature.books.presentation.BookEditorViewModel
import com.orionst.homebookkeeper.feature.books.presentation.BookListViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class BookViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: TestBookRepository
    private lateinit var saveBookWithPhotosUseCase: SaveBookWithPhotosUseCase
    private lateinit var viewModel: BookEditorViewModel
    private lateinit var list: BookListViewModel

    private val book1 = Book(
        id = "b1",
        title = "The Hobbit",
        description = "Fantasy novel by J.R.R. Tolkien",
        cabinet = "Cabinet 1",
        shelf = "Shelf A",
        row = "Row 1",
    )
    private val book2 = Book(
        id = "b2",
        title = "Clean Code",
        description = "Software craftsmanship guide",
        cabinet = "Cabinet 2",
        shelf = "Shelf B",
        row = "Row 2",
    )
    private val book3 = Book(
        id = "b3",
        title = "War and Peace",
        description = "Classic Russian literature",
        cabinet = "Cabinet 1",
        shelf = "Shelf B",
        row = "Row 3",
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = TestBookRepository()
        repository.setBooks(listOf(book1, book2, book3))

        saveBookWithPhotosUseCase = SaveBookWithPhotosUseCase(repository) {
            it
        }

        viewModel = BookEditorViewModel(
            getBook = GetBookUseCase(repository),
            deleteBookUseCase = DeleteBookUseCase(repository),
            saveBookWithPhotosUseCase = saveBookWithPhotosUseCase,
        )
        list = BookListViewModel(ObserveBooksUseCase(repository))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test initial uiState loads all books`() = runTest {
        backgroundScope.launch {
            list.uiState.collect {}
        }
        advanceUntilIdle()

        val state = list.uiState.value
        assertEquals(3, state.books.size)
        assertEquals(2, state.availableCabinets.size) // Cabinet 1, Cabinet 2
        assertEquals(2, state.availableShelves.size) // Shelf A, Shelf B
        assertEquals(3, state.availableRows.size) // Row 1, Row 2, Row 3
    }

    @Test
    fun `test real-time search by title, description, cabinet, shelf, row`() = runTest {
        backgroundScope.launch {
            list.uiState.collect {}
        }
        advanceUntilIdle()

        // Search by Title
        list.onSearchQueryChange("  Hobbit  ")
        advanceUntilIdle()
        var state = list.uiState.value
        assertEquals(1, state.books.size)
        assertEquals("The Hobbit", state.books.first().title)

        // Search by Description
        list.onSearchQueryChange("craftsmanship")
        advanceUntilIdle()
        state = list.uiState.value
        assertEquals(1, state.books.size)
        assertEquals("Clean Code", state.books.first().title)

        // Search by Cabinet
        list.onSearchQueryChange("Cabinet 2")
        advanceUntilIdle()
        state = list.uiState.value
        assertEquals(1, state.books.size)
        assertEquals("Clean Code", state.books.first().title)

        // Search by Row
        list.onSearchQueryChange("Row 3")
        advanceUntilIdle()
        state = list.uiState.value
        assertEquals(1, state.books.size)
        assertEquals("War and Peace", state.books.first().title)
    }

    @Test
    fun `test filtering by specific location fields`() = runTest {
        backgroundScope.launch {
            list.uiState.collect {}
        }
        advanceUntilIdle()

        // Filter by Cabinet 1 (matches book1 and book3)
        list.onCabinetFilterChange("Cabinet 1")
        advanceUntilIdle()
        var state = list.uiState.value
        assertEquals(2, state.books.size)
        assertTrue(
            state.books.any {
                it.id == "b1"
            }
        )
        assertTrue(
            state.books.any {
                it.id == "b3"
            }
        )

        // Filter by Shelf B (matches book2 and book3)
        list.onCabinetFilterChange(null)
        list.onShelfFilterChange("Shelf B")
        advanceUntilIdle()
        state = list.uiState.value
        assertEquals(2, state.books.size)
        assertTrue(
            state.books.any {
                it.id == "b2"
            }
        )
        assertTrue(
            state.books.any {
                it.id == "b3"
            }
        )

        // Combine Cabinet 1 + Shelf B (matches book3 only)
        list.onCabinetFilterChange("Cabinet 1")
        advanceUntilIdle()
        state = list.uiState.value
        assertEquals(1, state.books.size)
        assertEquals("b3", state.books.first().id)
    }

    @Test
    fun `test clear filters resets query and location selections`() = runTest {
        backgroundScope.launch {
            list.uiState.collect {}
        }
        advanceUntilIdle()

        list.onSearchQueryChange("Hobbit")
        list.onCabinetFilterChange("Cabinet 1")
        list.onShelfFilterChange("Shelf A")
        list.onRowFilterChange("Row 1")
        advanceUntilIdle()

        assertTrue(list.uiState.value.isFilterActive)

        list.onClearFilters()
        advanceUntilIdle()

        val state = list.uiState.value
        assertFalse(state.isFilterActive)
        assertEquals("", state.searchQuery)
        assertNull(state.selectedCabinet)
        assertNull(state.selectedShelf)
        assertNull(state.selectedRow)
        assertEquals(3, state.books.size)
    }

    @Test
    fun clearingLocationFiltersPreservesSearchQuery() = runTest {
        backgroundScope.launch {
            list.uiState.collect {}
        }
        list.onSearchQueryChange("Hobbit")
        list.onCabinetFilterChange("Cabinet 2")
        advanceUntilIdle()
        assertTrue(list.uiState.value.books.isEmpty())

        list.onClearLocationFilters()
        advanceUntilIdle()

        val state = list.uiState.value
        assertEquals("Hobbit", state.searchQuery)
        assertFalse(state.hasLocationFilters)
        assertEquals(listOf(book1), state.books)
    }

    @Test
    fun draftBecomesCleanWhenOriginalValuesAreRestored() = runTest {
        viewModel.selectBook(book1.id)
        advanceUntilIdle()
        assertFalse(viewModel.editorState.value.hasUnsavedChanges)

        viewModel.onAddPhoto("file:///new-cover.jpg")
        assertTrue(viewModel.editorState.value.hasUnsavedChanges)
        viewModel.onRemovePhoto("file:///new-cover.jpg")

        viewModel.onTitleChange("Another title")
        assertTrue(viewModel.editorState.value.hasUnsavedChanges)
        viewModel.onTitleChange(book1.title)
        assertFalse(viewModel.editorState.value.hasUnsavedChanges)
    }

    @Test
    fun missingBookClosesEditorAndReportsFailure() = runTest {
        viewModel.selectBook("missing")
        advanceUntilIdle()

        assertTrue(viewModel.selectionState.value.closeRequested)
        assertNull(viewModel.selectionState.value.selectedId)
        assertNotNull(viewModel.selectionState.value.notification)
    }

    @Test
    fun `test select book loads book details into editorState`() = runTest {
        backgroundScope.launch {
            list.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.selectBook("b1")
        advanceUntilIdle()

        val editor = viewModel.editorState.value
        assertEquals("b1", editor.id)
        assertEquals("The Hobbit", editor.title)
        assertEquals("Cabinet 1", editor.cabinet)
        assertTrue(editor.isEditingExistingBook)
    }

    @Test
    fun `test start new book resets editorState`() = runTest {
        backgroundScope.launch {
            list.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.selectBook("b1")
        advanceUntilIdle()
        viewModel.startNewBook()
        advanceUntilIdle()

        val editor = viewModel.editorState.value
        assertNull(editor.id)
        assertEquals("", editor.title)
        assertFalse(editor.isEditingExistingBook)
    }

    @Test
    fun `test save book validates title and updates repository`() = runTest {
        backgroundScope.launch {
            list.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.startNewBook()
        viewModel.onTitleChange("   ")
        viewModel.saveBook()
        advanceUntilIdle()

        // Title blank -> titleError set, save aborted
        assertNotNull(viewModel.editorState.value.titleError)

        viewModel.onTitleChange("Refactoring")
        viewModel.onDescriptionChange("Improving the Design of Existing Code")
        viewModel.onCabinetChange("Cabinet 3")
        viewModel.onShelfChange("Shelf C")
        viewModel.onRowChange("Row 1")
        viewModel.saveBook()
        advanceUntilIdle()

        val state = list.uiState.value
        assertTrue(viewModel.selectionState.value.closeRequested)
        viewModel.onEditorClosed()
        assertFalse(viewModel.selectionState.value.closeRequested)
        assertEquals(4, state.books.size)
        val savedBook = state.books.find {
            it.title == "Refactoring"
        }
        assertNotNull(savedBook)
        assertEquals("Cabinet 3", savedBook.cabinet)
    }

    @Test
    fun `test delete book removes book from repository`() = runTest {
        backgroundScope.launch {
            list.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.selectBook("b1")
        advanceUntilIdle()
        viewModel.deleteBook()
        advanceUntilIdle()

        val state = list.uiState.value
        assertEquals(2, state.books.size)
        assertNull(
            state.books.find {
                it.id == "b1"
            }
        )
        assertTrue(viewModel.selectionState.value.closeRequested)
    }

    @Test
    fun failedSaveLeavesEditorOpen() = runTest {
        repository.failSave = true
        viewModel.startNewBook()
        viewModel.onTitleChange("Draft")
        viewModel.saveBook()
        advanceUntilIdle()
        assertFalse(viewModel.selectionState.value.closeRequested)
        val editor = viewModel.editorState.value
        assertFalse(editor.isSaving)
        assertEquals("Draft", editor.title)
    }

    private class TestBookRepository : BookRepository {
        var failSave = false
        private val booksMap = mutableMapOf<String, Book>()
        private val booksFlow = MutableStateFlow<List<Book>>(emptyList())

        fun setBooks(books: List<Book>) {
            booksMap.clear()
            books.forEach {
                booksMap[it.id] = it
            }
            booksFlow.value = booksMap.values.toList()
        }

        override fun getBooks(): Flow<List<Book>> = booksFlow

        override suspend fun getBookById(id: String): Book? = booksMap[id]

        override suspend fun saveBook(book: Book, original: Book?): Book {
            check(!failSave)
            booksMap[book.id] = book
            booksFlow.value = booksMap.values.toList()
            return book
        }

        override suspend fun deleteBook(id: String, original: Book?) {
            booksMap.remove(id)
            booksFlow.value = booksMap.values.toList()
        }
    }
}

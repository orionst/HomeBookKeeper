package com.orionst.homebookkeeper.feature.books.presentation

import com.orionst.homebookkeeper.core.presentation.UiText
import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.scanner.presentation.AiScannerState

data class BookEditorUiState(
    val original: Book? = null,
    val id: String? = null,
    val createdAt: Long? = null,
    val title: String = "",
    val description: String = "",
    val cabinet: String = "",
    val shelf: String = "",
    val row: String = "",
    val photoUrls: List<String> = emptyList(),
    val scannerState: AiScannerState = AiScannerState.Idle,
    val titleError: UiText? = null,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val showCamera: Boolean = false,
    val showDeleteDialog: Boolean = false,
) {
    val isEditingExistingBook: Boolean
        get() = !id.isNullOrBlank()

    val hasUnsavedChanges: Boolean
        get() = title != original?.title.orEmpty() ||
            description != original?.description.orEmpty() ||
            cabinet != original?.cabinet.orEmpty() ||
            shelf != original?.shelf.orEmpty() ||
            row != original?.row.orEmpty() ||
            photoUrls != original?.photoUrls.orEmpty()

    val isBusy: Boolean
        get() = isSaving || isDeleting

    fun toBook(): Book {
        return Book(
            id = id ?: kotlin.uuid.Uuid.random().toString(),
            createdAt = createdAt ?: kotlin.time.Clock.System.now().toEpochMilliseconds(),
            title = title.trim(),
            description = description.trim(),
            cabinet = cabinet.trim(),
            shelf = shelf.trim(),
            row = row.trim(),
            photoUrls = photoUrls,
        )
    }

    companion object {
        fun fromBook(book: Book): BookEditorUiState {
            return BookEditorUiState(
                original = book,
                id = book.id,
                createdAt = book.createdAt,
                title = book.title,
                description = book.description,
                cabinet = book.cabinet,
                shelf = book.shelf,
                row = book.row,
                photoUrls = book.photoUrls,
            )
        }
    }
}

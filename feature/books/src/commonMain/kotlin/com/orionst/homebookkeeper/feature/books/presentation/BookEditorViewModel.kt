package com.orionst.homebookkeeper.feature.books.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orionst.homebookkeeper.feature.books.domain.usecase.DeleteBookUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.GetBookUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.SaveBookWithPhotosUseCase
import com.orionst.homebookkeeper.feature.books.resources.Res
import com.orionst.homebookkeeper.feature.books.resources.book_open_failure
import com.orionst.homebookkeeper.feature.books.resources.delete_failure
import com.orionst.homebookkeeper.feature.books.resources.delete_success
import com.orionst.homebookkeeper.feature.books.resources.error_empty_title
import com.orionst.homebookkeeper.feature.books.resources.save_failure
import com.orionst.homebookkeeper.feature.books.resources.save_success
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookEditorViewModel(
    private val getBook: GetBookUseCase,
    private val deleteBookUseCase: DeleteBookUseCase,
    private val saveBookWithPhotosUseCase: SaveBookWithPhotosUseCase,
) : ViewModel() {
    private val _editorState = MutableStateFlow(BookEditorUiState())
    val editorState: StateFlow<BookEditorUiState> = _editorState.asStateFlow()

    internal data class SelectionState(
        val selectedId: String? = null,
        val isCreating: Boolean = false,
        val closeRequested: Boolean = false,
        val notification: UiText? = null,
    )

    private val selection = MutableStateFlow(SelectionState())
    internal val selectionState = selection.asStateFlow()

    private var bookLoad: Job? = null

    fun selectBook(bookId: String?) {
        bookLoad?.cancel()
        selection.update {
            it.copy(selectedId = bookId, isCreating = false, closeRequested = false)
        }
        _editorState.value = BookEditorUiState()

        if (bookId != null) {
            bookLoad = viewModelScope.launch {
                val book = try {
                    getBook(bookId)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    null
                }

                if (selection.value.selectedId == bookId) {
                    if (book != null) {
                        _editorState.value = BookEditorUiState.fromBook(book)
                    } else {
                        selection.value = SelectionState(
                            closeRequested = true,
                            notification = UiText.StringResource(Res.string.book_open_failure),
                        )
                    }
                }
            }
        }
    }

    fun startNewBook() {
        bookLoad?.cancel()
        selection.update {
            it.copy(selectedId = null, isCreating = true, closeRequested = false)
        }
        _editorState.value = BookEditorUiState()
    }

    fun onTitleChange(title: String) {
        _editorState.update {
            it.copy(title = title, titleError = null)
        }
    }

    fun onDescriptionChange(desc: String) {
        _editorState.update {
            it.copy(description = desc)
        }
    }

    fun onCabinetChange(cabinet: String) {
        _editorState.update {
            it.copy(cabinet = cabinet)
        }
    }

    fun onShelfChange(shelf: String) {
        _editorState.update {
            it.copy(shelf = shelf)
        }
    }

    fun onRowChange(row: String) {
        _editorState.update {
            it.copy(row = row)
        }
    }

    fun onAddPhoto(photoUrl: String) {
        if (photoUrl.isNotBlank() && !editorState.value.photoUrls.contains(photoUrl)) {
            _editorState.update {
                it.copy(photoUrls = it.photoUrls + photoUrl)
            }
        }
    }

    fun onRemovePhoto(photoUrl: String) {
        _editorState.update {
            it.copy(
                photoUrls = it.photoUrls.filter { url ->
                    url != photoUrl
                }
            )
        }
    }

    fun onToggleCamera(show: Boolean) {
        _editorState.update {
            it.copy(showCamera = show)
        }
    }

    fun onToggleDeleteDialog(show: Boolean) {
        _editorState.update {
            it.copy(showDeleteDialog = show)
        }
    }

    fun onUseRecognizedTitle(title: String) {
        _editorState.update {
            it.copy(title = title, titleError = null)
        }
    }

    fun onUseRecognizedDescription(desc: String) {
        _editorState.update { current ->
            val updatedDesc = if (current.description.isBlank()) {
                desc
            } else {
                "${current.description}\n$desc"
            }

            current.copy(description = updatedDesc)
        }
    }

    fun saveBook() {
        val currentState = _editorState.value
        if (!currentState.isBusy) {
            if (currentState.title.isNotBlank()) {
                _editorState.update {
                    it.copy(isSaving = true)
                }
                viewModelScope.launch {
                    try {
                        val bookToSave = currentState.toBook()
                        val saved = saveBookWithPhotosUseCase(
                            book = bookToSave,
                            rawPhotoUris = currentState.photoUrls,
                            original = currentState.original,
                        )
                            .getOrThrow()

                        if (_editorState.value.id == currentState.id) {
                            _editorState.value = BookEditorUiState.fromBook(saved)
                            selection.value = SelectionState(
                                closeRequested = true,
                                notification = UiText.StringResource(Res.string.save_success),
                            )
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        _editorState.update {
                            it.copy(isSaving = false)
                        }
                        selection.update {
                            it.copy(notification = UiText.StringResource(Res.string.save_failure))
                        }
                    }
                }
            } else {
                _editorState.update {
                    it.copy(titleError = UiText.StringResource(Res.string.error_empty_title))
                }
            }
        }
    }

    fun deleteBook() {
        val currentState = _editorState.value
        val original = currentState.original
        if (!currentState.isBusy && original != null) {
            _editorState.update {
                it.copy(isDeleting = true, showDeleteDialog = false)
            }
            viewModelScope.launch {
                try {
                    deleteBookUseCase(original)

                    if (_editorState.value.id == original.id) {
                        _editorState.value = BookEditorUiState()
                        selection.value = SelectionState(
                            closeRequested = true,
                            notification = UiText.StringResource(Res.string.delete_success),
                        )
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    _editorState.update {
                        it.copy(isDeleting = false)
                    }
                    selection.update {
                        it.copy(notification = UiText.StringResource(Res.string.delete_failure))
                    }
                }
            }
        }
    }

    fun onEditorClosed() {
        selection.update {
            it.copy(closeRequested = false)
        }
    }

    fun clearNotification() {
        selection.update {
            it.copy(notification = null)
        }
    }
}

package com.orionst.homebookkeeper.feature.books.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orionst.homebookkeeper.feature.photos.presentation.PhotoViewModel
import com.orionst.homebookkeeper.feature.scanner.presentation.BookScannerViewModel
import com.orionst.homebookkeeper.resources.Res
import com.orionst.homebookkeeper.resources.discard_changes
import com.orionst.homebookkeeper.resources.discard_changes_message
import com.orionst.homebookkeeper.resources.discard_changes_title
import com.orionst.homebookkeeper.resources.keep_editing
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AdaptiveBookScreen(
    list: BookListViewModel,
    viewModel: BookEditorViewModel,
    scanner: BookScannerViewModel,
    photos: PhotoViewModel,
    modifier: Modifier = Modifier,
    catalogHeader: @Composable () -> Unit = {},
    camera: @Composable (onCapture: (String) -> Unit, onDismiss: () -> Unit) -> Unit,
) {
    val uiState by list.uiState.collectAsStateWithLifecycle()
    val draft by viewModel.editorState.collectAsStateWithLifecycle()
    val selection by viewModel.selectionState.collectAsStateWithLifecycle()
    val scan by scanner.state.collectAsStateWithLifecycle()
    val editorState = draft.copy(scannerState = scan)
    val photoUris by photos.photoUris.collectAsStateWithLifecycle()
    val photo: BookPhotoContent = { reference, description, imageModifier ->
        LifecycleStartEffect(photos, reference) {
            photos.onPhotoShown(reference)
            onStopOrDispose {
                photos.onPhotoHidden(reference)
            }
        }
        Cover(photoUris[reference], description, imageModifier)
    }
    val navigator = rememberListDetailPaneScaffoldNavigator<Nothing>()
    val listVisible =
        navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] != PaneAdaptedValue.Hidden
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember {
        SnackbarHostState()
    }
    var isAiScanMode by rememberSaveable {
        mutableStateOf(false)
    }
    val message = selection.notification?.asString()

    var leaveEditor by remember {
        mutableStateOf<(() -> Unit)?>(null)
    }
    val backBehavior = BackNavigationBehavior.PopUntilCurrentDestinationChange

    fun requestEditorExit(action: () -> Unit) {
        val currentDraft = viewModel.editorState.value
        val exitLocked = currentDraft.isBusy || viewModel.selectionState.value.closeRequested

        if (!exitLocked) {
            if (currentDraft.hasUnsavedChanges) {
                leaveEditor = action
            } else {
                action()
            }
        }
    }

    fun navigateBack() {
        requestEditorExit {
            scanner.reset()
            viewModel.selectBook(null)
            if (navigator.canNavigateBack(backBehavior)) {
                coroutineScope.launch {
                    navigator.navigateBack(backBehavior)
                }
            }
        }
    }

    fun showEditor() {
        if (navigator.currentDestination?.pane != ListDetailPaneScaffoldRole.Detail) {
            coroutineScope.launch {
                navigator.navigateTo(ListDetailPaneScaffoldRole.Detail)
            }
        }
    }

    fun addBook() {
        if (!selection.isCreating) {
            requestEditorExit {
                scanner.reset()
                viewModel.startNewBook()
                showEditor()
            }
        }
    }

    fun openScanner() {
        isAiScanMode = true
        viewModel.onToggleCamera(true)
    }

    fun dismissCamera() {
        isAiScanMode = false
        viewModel.onToggleCamera(false)
    }

    PlatformBackHandler(
        enabled = editorState.showCamera || navigator.canNavigateBack(backBehavior),
    ) {
        if (editorState.showCamera) dismissCamera() else navigateBack()
    }

    LaunchedEffect(selection.closeRequested) {
        if (selection.closeRequested) {
            if (navigator.canNavigateBack(backBehavior)) {
                navigator.navigateBack(backBehavior)
            }
            scanner.reset()
            viewModel.onEditorClosed()
        }
    }

    LaunchedEffect(selection.notification) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearNotification()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = if (editorState.showCamera) Modifier.clearAndSetSemantics {} else Modifier,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (listVisible && !editorState.showCamera) {
                    catalogHeader()
                }
            },
        ) { innerPadding ->
            ListDetailPaneScaffold(
                directive = navigator.scaffoldDirective,
                value = navigator.scaffoldValue,
                modifier = Modifier.padding(innerPadding),
                listPane = {
                    AnimatedPane {
                        BookListPane(
                            uiState = uiState,
                            photo = photo,
                            selectedBookId = selection.selectedId,
                            onSearchQueryChange = list::onSearchQueryChange,
                            onCabinetFilterChange = list::onCabinetFilterChange,
                            onShelfFilterChange = list::onShelfFilterChange,
                            onRowFilterChange = list::onRowFilterChange,
                            onClearFilters = list::onClearFilters,
                            onClearLocationFilters = list::onClearLocationFilters,
                            onBookClick = { book ->
                                if (selection.selectedId != book.id) {
                                    requestEditorExit {
                                        scanner.reset()
                                        viewModel.selectBook(book.id)
                                        showEditor()
                                    }
                                }
                            },
                            onAddBookClick = ::addBook,
                            snackbarHost = {
                                if (selection.selectedId == null && !selection.isCreating) {
                                    SnackbarHost(snackbarHostState)
                                }
                            },
                        )
                    }
                },
                detailPane = {
                    AnimatedPane {
                        val selectedId = selection.selectedId
                        if (selectedId != null && editorState.id != selectedId) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else if (selectedId != null || selection.isCreating) {
                            BookDetailPane(
                                editorState = editorState,
                                photo = photo,
                                onTitleChange = viewModel::onTitleChange,
                                onDescriptionChange = viewModel::onDescriptionChange,
                                onCabinetChange = viewModel::onCabinetChange,
                                onShelfChange = viewModel::onShelfChange,
                                onRowChange = viewModel::onRowChange,
                                onRemovePhoto = viewModel::onRemovePhoto,
                                onTakeClick = {
                                    isAiScanMode = false
                                    viewModel.onToggleCamera(true)
                                },
                                onAiScannerClick = ::openScanner,
                                onUseRecognizedTitle = viewModel::onUseRecognizedTitle,
                                onUseRecognizedDescription = viewModel::onUseRecognizedDescription,
                                onRetryScan = ::openScanner,
                                onSaveClick = viewModel::saveBook,
                                onDeleteClick = {
                                    viewModel.onToggleDeleteDialog(true)
                                },
                                onConfirmDelete = viewModel::deleteBook,
                                onDismissDeleteDialog = {
                                    viewModel.onToggleDeleteDialog(false)
                                },
                                onBackClick = ::navigateBack,
                                showBackButton = !listVisible,
                                snackbarHost = {
                                    SnackbarHost(snackbarHostState)
                                },
                            )
                        } else {
                            BookDetailPlaceholder(
                                hasBooks = uiState.books.isNotEmpty(),
                            )
                        }
                    }
                },
            )
        }

        leaveEditor?.let { action ->
            AlertDialog(
                onDismissRequest = {
                    leaveEditor = null
                },
                title = {
                    Text(stringResource(Res.string.discard_changes_title))
                },
                text = {
                    Text(stringResource(Res.string.discard_changes_message))
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            leaveEditor = null
                            action()
                        },
                    ) {
                        Text(stringResource(Res.string.discard_changes))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            leaveEditor = null
                        },
                    ) {
                        Text(stringResource(Res.string.keep_editing))
                    }
                },
            )
        }

        if (editorState.showCamera) {
            camera(
                { photoUri ->
                    viewModel.onAddPhoto(photoUri)
                    if (isAiScanMode) scanner.scan(photoUri)
                    dismissCamera()
                },
                ::dismissCamera,
            )
        }
    }
}

@Composable internal expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

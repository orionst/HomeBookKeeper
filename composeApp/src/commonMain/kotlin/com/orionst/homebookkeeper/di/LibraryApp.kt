package com.orionst.homebookkeeper.di

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.orionst.homebookkeeper.core.presentation.rememberScopedViewModelStoreOwner
import com.orionst.homebookkeeper.feature.auth.presentation.AuthViewModel
import com.orionst.homebookkeeper.feature.books.presentation.AdaptiveBookScreen
import com.orionst.homebookkeeper.feature.books.presentation.BookEditorViewModel
import com.orionst.homebookkeeper.feature.books.presentation.BookListViewModel
import com.orionst.homebookkeeper.feature.books.presentation.BookScannerContent
import com.orionst.homebookkeeper.feature.family.presentation.FamilyViewModel
import com.orionst.homebookkeeper.feature.photos.presentation.PhotoViewModel
import com.orionst.homebookkeeper.feature.scanner.domain.BookTextRecognizer
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizeBookCoverUseCase
import com.orionst.homebookkeeper.feature.scanner.presentation.AiScannerState
import com.orionst.homebookkeeper.feature.scanner.presentation.BookScannerComponent
import com.orionst.homebookkeeper.feature.scanner.presentation.BookScannerViewModel
import com.orionst.homebookkeeper.feature.sync.presentation.SyncViewModel
import com.orionst.homebookkeeper.workspace.CloudPanel
import com.orionst.homebookkeeper.workspace.LibraryViewModel

@Composable
fun LibraryApp(
    graph: LibraryGraph,
    recognizer: BookTextRecognizer,
    modifier: Modifier = Modifier,
    camera: @Composable (onCapture: (String) -> Unit, onDismiss: () -> Unit) -> Unit,
) {
    val root = viewModel {
        LibraryViewModel(graph.lifecycle)
    }

    LifecycleStartEffect(root) {
        root.onStart()
        onStopOrDispose {
            root.onStop()
        }
    }

    val active by root.library.collectAsStateWithLifecycle()
    val error by root.startupError.collectAsStateWithLifecycle()
    val library = active
    if (library != null) {
        key(library.key) {
            val owner = rememberScopedViewModelStoreOwner()
            CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                val photos = viewModel {
                    PhotoViewModel(library.resolvePhotoUri)
                }
                val scanner = viewModel {
                    BookScannerViewModel(RecognizeBookCoverUseCase(recognizer))
                }
                val editor = viewModel {
                    BookEditorViewModel(
                        getBook = library.getBook,
                        deleteBookUseCase = library.deleteBook,
                        saveBookWithPhotosUseCase = library.saveBook,
                    )
                }
                val list = viewModel {
                    BookListViewModel(library.observeBooks)
                }

                val auth = viewModel {
                    AuthViewModel(graph.workspace)
                }
                val account by auth.account.collectAsStateWithLifecycle()
                val family = viewModel(key = account?.uid) {
                    FamilyViewModel(graph.workspace)
                }
                val sync = library.sync?.let { coordinator ->
                    viewModel {
                        SyncViewModel(coordinator, graph.workspace::syncNow)
                    }
                }

                val photoUris by photos.photoUris.collectAsStateWithLifecycle()
                val scan by scanner.state.collectAsStateWithLifecycle()
                val scannerPanel: BookScannerContent? = if (scan !is AiScannerState.Idle) {
                    { onUseTitle, onUseDescription, onRetry, enabled ->
                        BookScannerComponent(
                            scannerState = scan,
                            onUseTitle = onUseTitle,
                            onUseDescription = onUseDescription,
                            onRetry = onRetry,
                            enabled = enabled,
                        )
                    }
                } else {
                    null
                }

                AdaptiveBookScreen(
                    list = list,
                    viewModel = editor,
                    photoUris = photoUris,
                    onPhotoShown = photos::onPhotoShown,
                    onPhotoHidden = photos::onPhotoHidden,
                    onScanPhoto = scanner::scan,
                    onResetScanner = scanner::reset,
                    modifier = modifier.fillMaxSize().statusBarsPadding(),
                    scanner = scannerPanel,
                    catalogHeader = {
                        CloudPanel(
                            auth = auth,
                            familyModel = family,
                            sync = sync,
                            startupError = error,
                        )
                    },
                    camera = camera,
                )
            }
        }
    } else {
        CircularProgressIndicator(modifier)
    }
}

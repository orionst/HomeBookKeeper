package com.orionst.homebookkeeper

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.orionst.homebookkeeper.core.presentation.rememberScopedViewModelStoreOwner
import com.orionst.homebookkeeper.core.uikit.HomeBookKeeperTheme
import com.orionst.homebookkeeper.di.LibraryApp
import com.orionst.homebookkeeper.di.LibraryGraph
import com.orionst.homebookkeeper.feature.photos.data.DesktopPhotos
import com.orionst.homebookkeeper.feature.photos.domain.DesktopPhotoUseCases
import com.orionst.homebookkeeper.feature.photos.presentation.DesktopCamera
import com.orionst.homebookkeeper.feature.photos.presentation.DesktopCameraViewModel
import com.orionst.homebookkeeper.feature.scanner.data.DesktopRecognizer
import com.orionst.homebookkeeper.resources.Res
import com.orionst.homebookkeeper.resources.app_name
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.close
import com.orionst.homebookkeeper.ui.messages.resources.owner
import java.io.File
import org.jetbrains.compose.resources.stringResource

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = stringResource(Res.string.app_name),
        state = rememberWindowState(width = 1080.dp, height = 760.dp),
    ) {
        val root = remember {
            File(System.getProperty("user.home"), ".homebookkeeper")
        }
        val graph = remember {
            LibraryGraph(DesktopPlatform(root))
        }
        val recognizer = remember {
            DesktopRecognizer(root)
        }
        DisposableEffect(graph) {
            onDispose {
                graph.close()
            }
        }
        HomeBookKeeperTheme {
            LibraryApp(graph, recognizer) { capture, dismiss ->
                DesktopCamera(
                    owner = window,
                    viewModel =
                        viewModel(viewModelStoreOwner = rememberScopedViewModelStoreOwner()) {
                            DesktopCameraViewModel(DesktopPhotoUseCases(DesktopPhotos))
                        },
                    onCapture = capture,
                    onDismiss = dismiss,
                )
            }
        }
    }
}

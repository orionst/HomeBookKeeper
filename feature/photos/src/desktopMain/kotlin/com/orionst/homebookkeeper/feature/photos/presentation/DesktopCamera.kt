package com.orionst.homebookkeeper.feature.photos.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orionst.homebookkeeper.feature.photos.resources.Res
import com.orionst.homebookkeeper.feature.photos.resources.camera_title
import com.orionst.homebookkeeper.feature.photos.resources.capture_photo
import com.orionst.homebookkeeper.feature.photos.resources.open_image
import com.orionst.homebookkeeper.feature.photos.resources.start_camera
import com.orionst.homebookkeeper.feature.photos.resources.switch_camera
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.cancel
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.skia.Image as SkiaImage

@Composable
fun DesktopCamera(
    owner: Frame,
    viewModel: DesktopCameraViewModel,
    onCapture: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val reportImage by rememberUpdatedState(onCapture)

    LaunchedEffect(state.selectedUri) {
        state.selectedUri?.let(reportImage)
    }

    val bytes = state.frame
    val bitmap = remember(bytes) {
        bytes?.let {
            SkiaImage.makeFromEncoded(it).toComposeImageBitmap()
        }
    }

    val openImageLabel = stringResource(Res.string.open_image)
    DesktopCameraContent(
        frame = bitmap,
        started = state.device != null,
        error = state.error,
        onCapture = viewModel::capture,
        onSwitchCamera = viewModel::switchCamera,
        onOpenImage = {
            chooseImage(owner, openImageLabel)?.let {
                viewModel.openImage(it.toPath().toUri().toString())
            }
        },
        onDismiss = onDismiss,
        modifier = modifier,
    )
}

private fun chooseImage(owner: Frame, title: String): File? {
    val dialog = FileDialog(owner, title, FileDialog.LOAD)
    return try {
        dialog.isVisible = true
        dialog.files.firstOrNull()
    } finally {
        dialog.dispose()
    }
}

@Composable
internal fun DesktopCameraContent(
    frame: ImageBitmap?,
    started: Boolean,
    error: StringResource?,
    onCapture: () -> Unit,
    onSwitchCamera: () -> Unit,
    onOpenImage: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            if (frame != null) {
                Image(
                    bitmap = frame,
                    contentDescription = stringResource(Res.string.camera_title),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                )
                Button(onClick = onCapture) {
                    Text(stringResource(Res.string.capture_photo))
                }
            } else if (started && error == null) {
                CircularProgressIndicator()
            }
            error?.let {
                Text(
                    text = stringResource(it),
                    modifier = Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                    },
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }
            TextButton(onClick = onSwitchCamera) {
                Text(
                    stringResource(
                        if (started) Res.string.switch_camera else Res.string.start_camera
                    )
                )
            }
            Button(onClick = onOpenImage) {
                Text(stringResource(Res.string.open_image))
            }
            TextButton(onClick = onDismiss) {
                Text(stringResource(MessagesRes.string.cancel))
            }
        }
    }
}

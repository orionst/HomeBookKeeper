package com.orionst.homebookkeeper.feature.photos.presentation

import android.Manifest
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Camera
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.orionst.homebookkeeper.R
import com.orionst.homebookkeeper.core.presentation.rememberScopedViewModelStoreOwner
import com.orionst.homebookkeeper.core.uikit.HomeBookKeeperTheme

@OptIn(ExperimentalPermissionsApi::class)
@Composable
internal fun BookCameraCapture(
    createCaptureModel: (ImageCapture) -> CaptureViewModel,
    onImageCaptured: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onError: (Throwable) -> Unit = {},
) {
    val cameraPermissionState = rememberPermissionState(permission = Manifest.permission.CAMERA)

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (cameraPermissionState.status.isGranted) {
            CameraPreviewContent(
                createCaptureModel = createCaptureModel,
                onImageCaptured = onImageCaptured,
                onDismiss = onDismiss,
                onError = onError,
            )
        } else {
            CameraPermissionRationaleContent(
                onRequestPermission = {
                    cameraPermissionState.launchPermissionRequest()
                },
                onDismiss = onDismiss,
            )
        }
    }
}

@Composable
private fun CameraPreviewContent(
    createCaptureModel: (ImageCapture) -> CaptureViewModel,
    onImageCaptured: (String) -> Unit,
    onDismiss: () -> Unit,
    onError: (Throwable) -> Unit,
    modifier: Modifier = Modifier,
) {
    val owner = LocalLifecycleOwner.current
    var lens by rememberSaveable {
        mutableStateOf(CameraSelector.LENS_FACING_BACK)
    }
    var flashEnabled by rememberSaveable {
        mutableStateOf(false)
    }
    var cameraAttempt by remember {
        mutableStateOf(0)
    }
    val reportError by rememberUpdatedState(onError)
    val reportImage by rememberUpdatedState(onImageCaptured)

    val context = LocalContext.current
    val session = remember(context, owner, lens, cameraAttempt) {
        CameraPreviewSession(context, lens)
    }
    val capture = key(session) {
        viewModel(viewModelStoreOwner = rememberScopedViewModelStoreOwner()) {
            createCaptureModel(session.imageCapture)
        }
    }
    val state by capture.state.collectAsStateWithLifecycle()
    var ready by
        remember(session) {
            mutableStateOf(false)
        }

    var cameraFailed by remember(session) {
        mutableStateOf(false)
    }

    LaunchedEffect(state) {
        when (val result = state) {
            is CaptureState.Saved -> reportImage(result.uri)
            is CaptureState.Failed -> reportError(result.error)
            else -> Unit
        }
    }

    DisposableEffect(session) {
        session.bind(
            owner,
            onReady = {
                ready = true
            },
            onError = {
                cameraFailed = true
                reportError(it)
            },
        )
        onDispose {
            session.close()
        }
    }

    Box(modifier.fillMaxSize()) {
        key(session) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { viewContext ->
                    PreviewView(viewContext).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        session.attach(surfaceProvider)
                    }
                },
            )
        }
        CameraControls(
            ready = ready,
            isCapturing = state == CaptureState.Capturing,
            cameraFailed = cameraFailed,
            captureFailed = state is CaptureState.Failed,
            onRetryCamera = {
                cameraAttempt++
            },
            flashEnabled = flashEnabled,
            onFlashChange = {
                flashEnabled = it
            },
            onSwitchCamera = {
                lens = if (lens == CameraSelector.LENS_FACING_BACK) {
                    CameraSelector.LENS_FACING_FRONT
                } else {
                    CameraSelector.LENS_FACING_BACK
                }
            },
            onCapture = {
                capture.capture(flash = flashEnabled)
            },
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun CameraControls(
    ready: Boolean,
    isCapturing: Boolean,
    cameraFailed: Boolean,
    captureFailed: Boolean,
    onRetryCamera: () -> Unit,
    flashEnabled: Boolean,
    onFlashChange: (Boolean) -> Unit,
    onSwitchCamera: () -> Unit,
    onCapture: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp).align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onDismiss,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color.Black.copy(alpha = 0.5f),
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconToggleButton(
                    checked = flashEnabled,
                    onCheckedChange = onFlashChange,
                    enabled = ready && !isCapturing,
                    colors = IconButtonDefaults.iconToggleButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.5f),
                        checkedContainerColor = Color.Black.copy(alpha = 0.5f),
                        contentColor = Color.White,
                        checkedContentColor = Color.Yellow,
                    ),
                ) {
                    Icon(
                        imageVector =
                            if (flashEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        contentDescription = stringResource(R.string.toggle_flash),
                    )
                }

                IconButton(
                    onClick = onSwitchCamera,
                    enabled = !isCapturing,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.5f),
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cameraswitch,
                        contentDescription = stringResource(R.string.switch_camera),
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (cameraFailed || captureFailed) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        text = stringResource(
                            if (cameraFailed) R.string.camera_start_error
                            else R.string.camera_capture_error
                        ),
                        modifier = Modifier.padding(12.dp).semantics {
                            liveRegion = LiveRegionMode.Polite
                        },
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (cameraFailed) {
                Button(onClick = onRetryCamera) {
                    Text(stringResource(R.string.camera_retry))
                }
            } else if (isCapturing || !ready) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp),
                )
            } else {
                IconButton(
                    onClick = onCapture,
                    modifier = Modifier.size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(4.dp),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.White,
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = stringResource(R.string.capture_photo),
                        modifier = Modifier.size(36.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionRationaleContent(
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Camera,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp),
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.camera_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.camera_permission_rationale),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRequestPermission,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.grant_permission))
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.cancel))
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun CameraPermissionRationalePreview() {
    HomeBookKeeperTheme {
        CameraPermissionRationaleContent(
            onRequestPermission = {},
            onDismiss = {},
        )
    }
}

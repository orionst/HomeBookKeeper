package com.orionst.homebookkeeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.orionst.homebookkeeper.core.uikit.HomeBookKeeperTheme
import com.orionst.homebookkeeper.di.LibraryApp
import com.orionst.homebookkeeper.feature.photos.data.CameraXPhotoCapture
import com.orionst.homebookkeeper.feature.photos.domain.CapturePhotoUseCase
import com.orionst.homebookkeeper.feature.photos.presentation.BookCameraCapture
import com.orionst.homebookkeeper.feature.photos.presentation.CaptureViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as BookApplication).container

        setContent {
            HomeBookKeeperTheme {
                LibraryApp(
                    graph = appContainer.graph,
                    recognizer = appContainer.recognizer,
                ) { capture, dismiss ->
                    BookCameraCapture(
                        createCaptureModel = { camera ->
                            val source = CameraXPhotoCapture(applicationContext, camera)
                            CaptureViewModel(CapturePhotoUseCase(source))
                        },
                        onImageCaptured = capture,
                        onDismiss = dismiss,
                    )
                }
            }
        }
    }
}

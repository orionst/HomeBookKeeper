package com.orionst.homebookkeeper.feature.photos.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.orionst.homebookkeeper.feature.photos.resources.Res
import com.orionst.homebookkeeper.feature.photos.resources.camera_unavailable
import com.orionst.homebookkeeper.feature.photos.resources.open_image
import com.orionst.homebookkeeper.feature.photos.resources.start_camera
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.cancel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule

class DesktopCameraContentTest {
    @get:Rule val compose = createComposeRule()

    private fun text(resource: StringResource) = runBlocking {
        getString(resource)
    }

    @Test
    fun desktopCameraControlsWorkWithoutAWebcam() {
        val started = mutableStateOf(false)
        val events = mutableListOf<String>()
        compose.setContent {
            DesktopCameraContent(
                frame = null,
                started = started.value,
                error = if (started.value) Res.string.camera_unavailable else null,
                onCapture = {
                    error("No frame")
                },
                onSwitchCamera = {
                    started.value = true
                },
                onOpenImage = {
                    events += "open"
                },
                onDismiss = {
                    events += "close"
                },
            )
        }
        compose.onNodeWithText(text(Res.string.start_camera)).performClick()
        compose.onNodeWithText(text(Res.string.camera_unavailable)).assertExists()
        compose.onNodeWithText(text(Res.string.open_image)).performClick()
        compose.onNodeWithText(text(MessagesRes.string.cancel)).performClick()
        compose.runOnIdle {
            assertEquals(listOf("open", "close"), events)
        }
    }
}

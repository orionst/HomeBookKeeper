package com.orionst.homebookkeeper.feature.photos.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orionst.homebookkeeper.feature.photos.domain.DesktopPhotoUseCases
import com.orionst.homebookkeeper.feature.photos.resources.Res
import com.orionst.homebookkeeper.feature.photos.resources.camera_unavailable
import com.orionst.homebookkeeper.feature.photos.resources.invalid_image
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.cancel
import com.orionst.homebookkeeper.ui.messages.resources.storage_problem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

data class DesktopCameraState(
    val device: Int? = null,
    val frame: ByteArray? = null,
    val error: StringResource? = null,
    val selectedUri: String? = null,
)

class DesktopCameraViewModel(private val photos: DesktopPhotoUseCases) : ViewModel() {
    private val current = MutableStateFlow(DesktopCameraState())
    val state = current.asStateFlow()
    private var preview: Job? = null
    private var selection: Job? = null

    fun switchCamera() {
        val device = if (current.value.device == 0) 1 else 0
        val previous = preview
        previous?.cancel()

        current.value = DesktopCameraState(device = device)

        preview = viewModelScope.launch {
            previous?.join()
            try {
                photos.preview(device) { bytes ->
                    if (isActive)
                        current.update {
                            it.copy(frame = bytes)
                        }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: LinkageError) {
                unavailable()
            } catch (_: Exception) {
                unavailable()
            }
        }
    }

    private fun unavailable() {
        current.update {
            it.copy(error = Res.string.camera_unavailable)
        }
    }

    fun capture() {
        current.value.frame?.let { frame ->
            select {
                photos.capture(frame)
            }
        }
    }

    fun openImage(uri: String) = select {
        photos.selectImage(uri)
    }

    private fun select(resolve: suspend () -> String?) {
        if (selection?.isActive != true) {
            selection = viewModelScope.launch {
                try {
                    val uri = resolve()
                    current.update {
                        if (uri == null) {
                            it.copy(error = Res.string.invalid_image)
                        } else {
                            it.copy(selectedUri = uri)
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    current.update {
                        it.copy(error = MessagesRes.string.storage_problem)
                    }
                }
            }
        }
    }
}

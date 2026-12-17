package com.orionst.homebookkeeper.feature.photos.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orionst.homebookkeeper.feature.photos.domain.CapturePhotoUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal sealed interface CaptureState {
    data object Ready : CaptureState

    data object Capturing : CaptureState

    data class Saved(val uri: String) : CaptureState

    data class Failed(val error: Throwable) : CaptureState
}

internal class CaptureViewModel(private val takePhoto: CapturePhotoUseCase) : ViewModel() {
    private val current = MutableStateFlow<CaptureState>(CaptureState.Ready)
    val state = current.asStateFlow()

    fun capture(flash: Boolean) {
        if (current.value != CaptureState.Capturing) {
            current.value = CaptureState.Capturing
            viewModelScope.launch {
                current.value = try {
                    CaptureState.Saved(takePhoto(flash))
                } catch (cancelled: CancellationException) {
                    current.value = CaptureState.Ready
                    throw cancelled
                } catch (error: Exception) {
                    CaptureState.Failed(error)
                }
            }
        }
    }
}

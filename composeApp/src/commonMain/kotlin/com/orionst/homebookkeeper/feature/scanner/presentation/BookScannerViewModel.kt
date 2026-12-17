package com.orionst.homebookkeeper.feature.scanner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizeBookCoverUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookScannerViewModel(private val recognize: RecognizeBookCoverUseCase) : ViewModel() {
    private val current = MutableStateFlow<AiScannerState>(AiScannerState.Idle)
    val state = current.asStateFlow()
    private var scan: Job? = null

    fun reset() {
        scan?.cancel()
        current.value = AiScannerState.Idle
    }

    fun scan(uri: String) {
        reset()
        current.value = AiScannerState.Analyzing
        scan = viewModelScope.launch {
            current.value = recognize(uri)
                .fold(
                    onSuccess = {
                        AiScannerState.Success(it)
                    },
                    onFailure = {
                        AiScannerState.Error("")
                    },
                )
        }
    }
}

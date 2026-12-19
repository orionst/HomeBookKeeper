package com.orionst.homebookkeeper.feature.scanner.presentation

import com.orionst.homebookkeeper.feature.scanner.domain.RecognizedTextResult

sealed interface AiScannerState {
    data object Idle : AiScannerState

    data object Analyzing : AiScannerState

    data class Success(val result: RecognizedTextResult) : AiScannerState

    data class Error(val message: String) : AiScannerState
}

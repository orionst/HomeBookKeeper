package com.orionst.homebookkeeper.feature.scanner.domain

fun interface BookTextRecognizer {
    suspend fun recognizeTextFromUriString(uriString: String): RecognizedTextResult
}

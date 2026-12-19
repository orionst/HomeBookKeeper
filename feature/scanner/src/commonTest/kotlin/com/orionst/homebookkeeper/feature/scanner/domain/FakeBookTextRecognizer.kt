package com.orionst.homebookkeeper.feature.scanner.domain

class FakeBookTextRecognizer(
    private val resultToReturn: RecognizedTextResult = RecognizedTextResult(),
    private val shouldThrow: Boolean = false,
) : BookTextRecognizer {

    override suspend fun recognizeTextFromUriString(uriString: String): RecognizedTextResult {
        if (shouldThrow) throw RuntimeException("Scanning failed")
        return resultToReturn
    }
}

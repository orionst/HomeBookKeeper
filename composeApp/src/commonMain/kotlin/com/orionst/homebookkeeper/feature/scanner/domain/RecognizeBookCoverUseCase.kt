package com.orionst.homebookkeeper.feature.scanner.domain

class RecognizeBookCoverUseCase(private val textRecognizer: BookTextRecognizer) {
    suspend operator fun invoke(imageUriString: String): Result<RecognizedTextResult> {
        return try {
            val result = textRecognizer.recognizeTextFromUriString(imageUriString)
            Result.success(result)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

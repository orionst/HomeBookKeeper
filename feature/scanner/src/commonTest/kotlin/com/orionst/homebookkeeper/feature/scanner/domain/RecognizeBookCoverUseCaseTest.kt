package com.orionst.homebookkeeper.feature.scanner.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class RecognizeBookCoverUseCaseTest {

    @Test
    fun `test RecognizeBookCoverUseCase returns success when recognizer succeeds`() = runTest {
        val fakeRecognizer = FakeBookTextRecognizer(
            resultToReturn = RecognizedTextResult(
                rawText = "Clean Code\nRobert C. Martin",
                candidateTitle = "Clean Code",
                candidateDescription = "Robert C. Martin",
            )
        )
        val useCase = RecognizeBookCoverUseCase(fakeRecognizer)

        val result = useCase("file:///test/path.jpg")

        assertTrue(result.isSuccess)
        val recognized = result.getOrNull()
        assertEquals("Clean Code", recognized?.candidateTitle)
        assertEquals("Robert C. Martin", recognized?.candidateDescription)
    }

    @Test
    fun `test RecognizeBookCoverUseCase returns failure when recognizer throws`() = runTest {
        val fakeRecognizer = FakeBookTextRecognizer(shouldThrow = true)
        val useCase = RecognizeBookCoverUseCase(fakeRecognizer)

        val result = useCase("file:///test/path.jpg")

        assertTrue(result.isFailure)
    }
}

package com.orionst.homebookkeeper.feature.scanner.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizedTextResult
import com.orionst.homebookkeeper.feature.scanner.resources.Res
import com.orionst.homebookkeeper.feature.scanner.resources.use_recognized_desc
import com.orionst.homebookkeeper.feature.scanner.resources.use_recognized_title
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule

class BookScannerComponentTest {
    @get:Rule val compose = createComposeRule()

    private fun text(resource: StringResource) = runBlocking {
        getString(resource)
    }

    @Test
    fun longRecognitionResultsScrollWithTheEditor() {
        val result = RecognizedTextResult(
            candidateTitle = "Title",
            candidateDescription = "Long text ".repeat(300),
        )
        var title = ""
        var description = ""
        compose.setContent {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                BookScannerComponent(
                    scannerState = AiScannerState.Success(result),
                    onUseTitle = {
                        title = it
                    },
                    onUseDescription = {
                        description = it
                    },
                    onRetry = {},
                )
            }
        }
        compose
            .onNodeWithText(text(Res.string.use_recognized_title))
            .performScrollTo()
            .performClick()
        compose
            .onNodeWithText(text(Res.string.use_recognized_desc))
            .performScrollTo()
            .performClick()
        compose.runOnIdle {
            assertEquals(result.candidateTitle, title)
            assertEquals(result.candidateDescription, description)
        }
    }
}

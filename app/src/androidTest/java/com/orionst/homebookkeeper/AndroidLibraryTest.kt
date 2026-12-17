package com.orionst.homebookkeeper

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.platform.app.InstrumentationRegistry
import com.orionst.homebookkeeper.feature.scanner.data.MlKitBookTextRecognizer
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AndroidLibraryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private val isRussian: Boolean
        get() = context.resources.configuration.locales[0].language == "ru"

    private fun openNewBook() {
        val add = if (isRussian) "Добавить книгу" else "Add New Book"
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText(add).fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitForIdle()
        compose.onNodeWithText(add).performSemanticsAction(SemanticsActions.OnClick)
    }

    @Test
    fun openEditor() {
        openNewBook()
        compose.waitForIdle()
        assertTrue(compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size >= 2)
    }

    @Test
    fun emptyTitleExposesTheErrorOnTheField() {
        openNewBook()
        val save = if (isRussian) "Сохранить" else "Save"
        val title = if (isRussian) "Название" else "Title"
        val required = if (isRussian) "Обязательное поле" else "Required field"
        val error =
            if (isRussian) "Название книги не может быть пустым" else "Book title cannot be empty"

        val saveButton = compose.onNodeWithText(save)
        compose.waitForIdle()
        val titleField = hasSetTextAction() and hasText(title)
        compose.onNode(
            titleField and
                SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, required)
        ).assertExists()
        saveButton.performSemanticsAction(SemanticsActions.OnClick)
        val errorMessage = compose.onNodeWithText(error)
        compose.waitUntil(5_000) {
            errorMessage.isDisplayed()
        }
        compose.onNode(
            titleField and SemanticsMatcher.expectValue(SemanticsProperties.Error, error)
        ).assertExists()
    }

    @Test
    fun cameraCanBeDismissedWithoutLosingEditor() {
        val photo = if (isRussian) "Сделать фото" else "Take Photo"
        openNewBook()
        compose.onNodeWithText(photo).performScrollTo().performClick()
        val account = if (isRussian) "Аккаунт и синхронизация" else "Account and sync"
        compose.onNode(hasText(account) or hasContentDescription(account)).assertDoesNotExist()

        if (
            context.checkSelfPermission(Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        ) {
            compose.onNodeWithContentDescription(context.getString(R.string.back)).performClick()
        } else {
            compose
                .onNodeWithText(context.getString(R.string.cancel))
                .performScrollTo()
                .performClick()
        }
        compose.onNodeWithText(photo).assertExists()
    }

    @Test
    fun recognizesRussianTitle() = runBlocking {
        val file = File.createTempFile("cover", ".png", context.cacheDir)
        try {
            val image = Bitmap.createBitmap(900, 220, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(image)
            canvas.drawColor(Color.WHITE)
            canvas.drawText(
                "БИБЛИОТЕКА",
                40f,
                140f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 90f
                    isFakeBoldText = true
                },
            )
            file.outputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            val result = MlKitBookTextRecognizer(context)
                .recognizeTextFromUriString(Uri.fromFile(file).toString())
            assertTrue(result.rawText, result.candidateTitle.contains("БИБЛИОТЕКА"))
        } finally {
            file.delete()
        }
    }
}

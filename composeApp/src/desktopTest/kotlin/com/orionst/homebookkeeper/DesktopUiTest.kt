package com.orionst.homebookkeeper

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.orionst.homebookkeeper.core.uikit.HomeBookKeeperTheme
import com.orionst.homebookkeeper.di.LibraryApp
import com.orionst.homebookkeeper.di.LibraryGraph
import com.orionst.homebookkeeper.feature.scanner.data.DesktopRecognizer
import com.orionst.homebookkeeper.feature.scanner.domain.BookTextRecognizer
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizedTextResult
import com.orionst.homebookkeeper.resources.Res
import com.orionst.homebookkeeper.resources.add_book_title
import com.orionst.homebookkeeper.resources.ai_recognition
import com.orionst.homebookkeeper.resources.back
import com.orionst.homebookkeeper.resources.book_title
import com.orionst.homebookkeeper.resources.close
import com.orionst.homebookkeeper.resources.delete
import com.orionst.homebookkeeper.resources.discard_changes
import com.orionst.homebookkeeper.resources.discard_changes_title
import com.orionst.homebookkeeper.resources.empty_library_title
import com.orionst.homebookkeeper.resources.error_empty_title
import com.orionst.homebookkeeper.resources.keep_editing
import com.orionst.homebookkeeper.resources.profile
import com.orionst.homebookkeeper.resources.remove_photo_number
import com.orionst.homebookkeeper.resources.save
import com.orionst.homebookkeeper.resources.signin
import com.orionst.homebookkeeper.resources.use_recognized_title
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule

class DesktopUiTest {
    @get:Rule val compose = createComposeRule()

    private fun text(resource: StringResource, vararg args: Any) = runBlocking {
        getString(resource, *args)
    }

    private fun withLibrary(test: (File, LibraryGraph) -> Unit) {
        val root = Files.createTempDirectory("editor-test").toFile()
        try {
            LibraryGraph(DesktopPlatform(root)).use { library ->
                test(root, library)
            }
        } finally {
            root.deleteRecursively()
        }
    }

    private fun openNewBook() {
        val add = hasText(text(Res.string.add_book_title)) and hasClickAction()
        compose.waitUntil(5_000) {
            compose.onAllNodes(add).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNode(add).performClick()
    }

    @Test
    fun openEditor() = withLibrary { root, library ->
        val recognizer = DesktopRecognizer(root)
        compose.setContent {
            HomeBookKeeperTheme {
                LibraryApp(library, recognizer) { _, _ -> }
            }
        }
        compose.onNodeWithText(text(Res.string.profile)).performClick()
        compose.onNodeWithText(text(Res.string.signin)).assertExists()
        compose.onNodeWithText(text(Res.string.close)).performScrollTo().performClick()
        openNewBook()
        compose.onNodeWithText(text(Res.string.book_title)).assertExists()
    }

    @Test
    fun leavingTheEditorRequiresConfirmationForAChangedDraft() = withLibrary { _, library ->
        val recognizer = BookTextRecognizer {
            RecognizedTextResult(candidateTitle = "")
        }
        compose.setContent {
            HomeBookKeeperTheme {
                LibraryApp(library, recognizer) { _, _ -> }
            }
        }
        openNewBook()
        compose.onNode(hasSetTextAction() and hasText(text(Res.string.book_title)))
            .performTextReplacement("Draft title")

        val closeEditor = compose.onNode(
            hasContentDescription(text(Res.string.back)) or
                hasContentDescription(text(Res.string.close))
        )
        closeEditor.performClick()
        compose.onNodeWithText(text(Res.string.discard_changes_title)).assertExists()
        compose.onNodeWithText(text(Res.string.keep_editing)).performClick()
        compose.onNode(hasSetTextAction() and hasText("Draft title")).assertExists()

        closeEditor.performClick()
        compose.onNodeWithText(text(Res.string.discard_changes)).performClick()
        compose.onNodeWithText(text(Res.string.empty_library_title)).assertExists()
        compose.onNodeWithText(text(Res.string.save)).assertDoesNotExist()
    }

    @Test
    fun scanSaveEditAndDeleteBook() = withLibrary { root, library ->
        val image = File(root, "cover.png")
        ImageIO.write(BufferedImage(80, 80, BufferedImage.TYPE_INT_RGB), "png", image)
        val title = "Scanned title"
        val recognizer = BookTextRecognizer {
            RecognizedTextResult(candidateTitle = title)
        }
        compose.setContent {
            HomeBookKeeperTheme {
                LibraryApp(library, recognizer) { capture, _ ->
                    Button(
                        onClick = {
                            capture(image.toPath().toUri().toString())
                        }
                    ) {
                        Text("Simulate capture")
                    }
                }
            }
        }

        fun click(resource: StringResource) {
            compose.onNodeWithText(text(resource)).performScrollTo().performClick()
        }

        fun openBook(name: String) {
            val item = hasText(name) and hasClickAction() and !hasSetTextAction()
            compose.waitUntil(5_000) {
                compose.onAllNodes(item).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNode(item).performClick()
        }

        openNewBook()
        compose.onNodeWithText(text(Res.string.save)).performClick()
        compose.onNodeWithText(text(Res.string.error_empty_title)).assertExists()
        compose.onNode(hasSetTextAction() and hasText(text(Res.string.book_title)))
            .assertIsFocused()
        click(Res.string.ai_recognition)
        compose.onNodeWithText("Simulate capture").performClick()
        click(Res.string.use_recognized_title)
        compose.onNodeWithText(text(Res.string.save)).performClick()
        openBook(title)

        val removePhoto = text(Res.string.remove_photo_number, 1)
        compose.onNodeWithContentDescription(removePhoto).performScrollTo().performClick()
        compose.onNodeWithContentDescription(removePhoto).assertDoesNotExist()
        compose
            .onNode(hasSetTextAction() and hasText(title))
            .performTextReplacement("Updated title")
        compose.onNodeWithText(text(Res.string.save)).performClick()
        openBook("Updated title")
        compose.onNodeWithText(text(Res.string.delete)).performClick()
        compose
            .onNode(hasText(text(Res.string.delete)) and hasAnyAncestor(isDialog()))
            .performClick()
        val empty = text(Res.string.empty_library_title)
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText(empty).fetchSemanticsNodes().isNotEmpty()
        }
    }
}

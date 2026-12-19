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
import com.orionst.homebookkeeper.feature.auth.resources.Res as AuthRes
import com.orionst.homebookkeeper.feature.auth.resources.signin
import com.orionst.homebookkeeper.feature.books.resources.Res as BooksRes
import com.orionst.homebookkeeper.feature.books.resources.add_book_title
import com.orionst.homebookkeeper.feature.books.resources.back
import com.orionst.homebookkeeper.feature.books.resources.delete
import com.orionst.homebookkeeper.feature.books.resources.discard_changes
import com.orionst.homebookkeeper.feature.books.resources.discard_changes_title
import com.orionst.homebookkeeper.feature.books.resources.empty_library_title
import com.orionst.homebookkeeper.feature.books.resources.error_empty_title
import com.orionst.homebookkeeper.feature.books.resources.keep_editing
import com.orionst.homebookkeeper.feature.books.resources.remove_photo_number
import com.orionst.homebookkeeper.feature.books.resources.save
import com.orionst.homebookkeeper.feature.scanner.data.DesktopRecognizer
import com.orionst.homebookkeeper.feature.scanner.domain.BookTextRecognizer
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizedTextResult
import com.orionst.homebookkeeper.feature.scanner.resources.Res as ScannerRes
import com.orionst.homebookkeeper.feature.scanner.resources.use_recognized_title
import com.orionst.homebookkeeper.resources.Res
import com.orionst.homebookkeeper.resources.profile
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.ai_recognition
import com.orionst.homebookkeeper.ui.messages.resources.book_title
import com.orionst.homebookkeeper.ui.messages.resources.close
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
        val add = hasText(text(BooksRes.string.add_book_title)) and hasClickAction()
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
        compose.onNodeWithText(text(AuthRes.string.signin)).assertExists()
        compose.onNodeWithText(text(MessagesRes.string.close)).performScrollTo().performClick()
        openNewBook()
        compose.onNodeWithText(text(MessagesRes.string.book_title)).assertExists()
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
        compose.onNode(hasSetTextAction() and hasText(text(MessagesRes.string.book_title)))
            .performTextReplacement("Draft title")

        val closeEditor = compose.onNode(
            hasContentDescription(text(BooksRes.string.back)) or
                hasContentDescription(text(MessagesRes.string.close))
        )
        closeEditor.performClick()
        compose.onNodeWithText(text(BooksRes.string.discard_changes_title)).assertExists()
        compose.onNodeWithText(text(BooksRes.string.keep_editing)).performClick()
        compose.onNode(hasSetTextAction() and hasText("Draft title")).assertExists()

        closeEditor.performClick()
        compose.onNodeWithText(text(BooksRes.string.discard_changes)).performClick()
        compose.onNodeWithText(text(BooksRes.string.empty_library_title)).assertExists()
        compose.onNodeWithText(text(BooksRes.string.save)).assertDoesNotExist()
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
        compose.onNodeWithText(text(BooksRes.string.save)).performClick()
        compose.onNodeWithText(text(BooksRes.string.error_empty_title)).assertExists()
        compose.onNode(hasSetTextAction() and hasText(text(MessagesRes.string.book_title)))
            .assertIsFocused()
        click(MessagesRes.string.ai_recognition)
        compose.onNodeWithText("Simulate capture").performClick()
        click(ScannerRes.string.use_recognized_title)
        compose.onNodeWithText(text(BooksRes.string.save)).performClick()
        openBook(title)

        val removePhoto = text(BooksRes.string.remove_photo_number, 1)
        compose.onNodeWithContentDescription(removePhoto).performScrollTo().performClick()
        compose.onNodeWithContentDescription(removePhoto).assertDoesNotExist()
        compose
            .onNode(hasSetTextAction() and hasText(title))
            .performTextReplacement("Updated title")
        compose.onNodeWithText(text(BooksRes.string.save)).performClick()
        openBook("Updated title")
        compose.onNodeWithText(text(BooksRes.string.delete)).performClick()
        compose
            .onNode(hasText(text(BooksRes.string.delete)) and hasAnyAncestor(isDialog()))
            .performClick()
        val empty = text(BooksRes.string.empty_library_title)
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText(empty).fetchSemanticsNodes().isNotEmpty()
        }
    }
}

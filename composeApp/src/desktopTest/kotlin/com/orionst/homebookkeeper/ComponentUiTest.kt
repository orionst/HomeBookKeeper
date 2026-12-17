package com.orionst.homebookkeeper

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.orionst.homebookkeeper.core.presentation.ActionState
import com.orionst.homebookkeeper.feature.auth.presentation.SignInForm
import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.books.presentation.BookListItem
import com.orionst.homebookkeeper.feature.books.presentation.LocationFilterBar
import com.orionst.homebookkeeper.feature.family.domain.Family
import com.orionst.homebookkeeper.feature.family.domain.Member
import com.orionst.homebookkeeper.feature.family.presentation.FamilyPanel
import com.orionst.homebookkeeper.feature.photos.presentation.DesktopCameraContent
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizedTextResult
import com.orionst.homebookkeeper.feature.scanner.presentation.AiScannerState
import com.orionst.homebookkeeper.feature.scanner.presentation.BookScannerComponent
import com.orionst.homebookkeeper.feature.sync.domain.Change
import com.orionst.homebookkeeper.feature.sync.domain.Conflict
import com.orionst.homebookkeeper.feature.sync.domain.Field
import com.orionst.homebookkeeper.feature.sync.presentation.ConflictPanel
import com.orionst.homebookkeeper.resources.Res
import com.orionst.homebookkeeper.resources.all_shelves
import com.orionst.homebookkeeper.resources.camera_unavailable
import com.orionst.homebookkeeper.resources.cancel
import com.orionst.homebookkeeper.resources.clear_filters
import com.orionst.homebookkeeper.resources.confirm
import com.orionst.homebookkeeper.resources.email
import com.orionst.homebookkeeper.resources.hide_password
import com.orionst.homebookkeeper.resources.open_image
import com.orionst.homebookkeeper.resources.password
import com.orionst.homebookkeeper.resources.remove_member
import com.orionst.homebookkeeper.resources.removed
import com.orionst.homebookkeeper.resources.reset
import com.orionst.homebookkeeper.resources.shelf
import com.orionst.homebookkeeper.resources.show_password
import com.orionst.homebookkeeper.resources.signin
import com.orionst.homebookkeeper.resources.signup
import com.orionst.homebookkeeper.resources.start_camera
import com.orionst.homebookkeeper.resources.use_recognized_desc
import com.orionst.homebookkeeper.resources.use_recognized_title
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule

class ComponentUiTest {
    @get:Rule val compose = createComposeRule()

    private fun text(resource: StringResource) = runBlocking {
        getString(resource)
    }

    @Test
    fun signInFormForwardsCredentialsAndRespectsBusyState() {
        val busy = mutableStateOf(false)
        var credentials: Pair<String, String>? = null
        var reset: String? = null
        compose.setContent {
            SignInForm(
                busy = busy.value,
                onSignIn = { email, password ->
                    credentials = email to password
                },
                onRegister = { _, _ ->
                    error("Unexpected registration")
                },
                onResetPassword = {
                    reset = it
                },
                modifier = Modifier.testTag("form"),
            )
        }
        compose.onNodeWithTag("form").assertExists()
        compose.onNodeWithText(text(Res.string.signin)).assertIsNotEnabled()
        val fields = compose.onAllNodes(hasSetTextAction())
        fields[0].performTextInput("test@example.org")
        fields[1].performTextInput("passphrase")
        compose.onNodeWithContentDescription(text(Res.string.show_password)).performClick()
        compose.onNodeWithContentDescription(text(Res.string.hide_password)).assertExists()
        compose.onNodeWithText(text(Res.string.signin)).performClick()
        compose.onNodeWithText(text(Res.string.reset)).performClick()
        compose.runOnIdle {
            assertEquals("test@example.org" to "passphrase", credentials)
            assertEquals("test@example.org", reset)
            busy.value = true
        }
        compose.onNodeWithText(text(Res.string.signup)).assertIsNotEnabled()
    }

    @Test
    fun memberRemovalRequiresExplicitConfirmation() {
        val member = Member("guest", "guest@example.org")
        var removed: Member? = null
        compose.setContent {
            FamilyPanel(
                userId = "owner",
                family = Family("family", "Home", "owner", listOf(member)),
                invitations = emptyList(),
                action = ActionState(),
                onCreate = {},
                onRespond = { _, _ -> },
                onInvite = {},
                onRemove = {
                    removed = it
                },
                onRefresh = {},
            )
        }
        val remove = hasText(text(Res.string.remove_member)) and hasClickAction()
        compose.onNode(remove).performClick()
        compose.onNodeWithText(text(Res.string.cancel)).performClick()
        compose.runOnIdle {
            assertNull(removed)
        }
        compose.onNode(remove).performClick()
        compose.onNode(remove and hasAnyAncestor(isDialog())).performClick()
        compose.runOnIdle {
            assertEquals(member, removed)
        }
    }

    @Test
    fun conflictRequiresChoiceForEveryField() {
        val base = Book(title = "Initial", shelf = "1")
        val item = Conflict(
            Change(base),
            Change(base.copy(title = "Local", shelf = "2")),
            Change(base.copy(title = "Remote", shelf = "3")),
            "v2",
        )
        var choices: Set<Field>? = null
        compose.setContent {
            ConflictPanel(
                item,
                ActionState(),
                onResolve = {
                    choices = it
                },
            )
        }
        val confirm = compose.onNodeWithText(text(Res.string.confirm))
        confirm.assertIsNotEnabled()
        compose.onNodeWithText(" · Remote", substring = true).performClick()
        confirm.assertIsNotEnabled()
        compose.onNodeWithText(" · 2", substring = true).performClick()
        confirm.assertIsEnabled().performClick()
        compose.runOnIdle {
            assertEquals(setOf(Field.Title), choices)
        }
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

    @Test
    fun shelfChangeAndResetAreIndependentOfOtherFilters() {
        val shelf = mutableStateOf<String?>(null)
        compose.setContent {
            LocationFilterBar(
                selectedCabinet = null,
                selectedShelf = shelf.value,
                selectedRow = null,
                availableCabinets = listOf("A"),
                availableShelves = listOf("B"),
                availableRows = listOf("C"),
                onCabinetFilterChange = {
                    error("Unexpected cabinet change")
                },
                onShelfFilterChange = {
                    shelf.value = it
                },
                onRowFilterChange = {
                    error("Unexpected row change")
                },
                onClearFilters = {
                    shelf.value = null
                },
                isFilterActive = shelf.value != null,
            )
        }
        compose.onNodeWithText(text(Res.string.all_shelves)).performClick()
        compose.onNodeWithText("B").performClick()
        compose.runOnIdle {
            assertEquals("B", shelf.value)
        }
        compose.onNodeWithText(text(Res.string.clear_filters)).performClick()
        compose.runOnIdle {
            assertNull(shelf.value)
        }
    }

    @Test
    fun selectedBookIsExposedToAccessibility() {
        val book = Book(title = "Selected book")
        val selected = mutableStateOf(false)
        compose.setContent {
            BookListItem(
                book,
                selected.value,
                onClick = {
                    selected.value = true
                },
                photo = { _, _, _ -> },
            )
        }
        val item = compose.onNodeWithText(book.title)
        item.assertIsNotSelected().performClick()
        item.assertIsSelected()
    }

    @Test
    fun desktopCameraControlsWorkWithoutAWebcam() {
        val started = mutableStateOf(false)
        val events = mutableListOf<String>()
        compose.setContent {
            DesktopCameraContent(
                frame = null,
                started = started.value,
                error = if (started.value) Res.string.camera_unavailable else null,
                onCapture = {
                    error("No frame")
                },
                onSwitchCamera = {
                    started.value = true
                },
                onOpenImage = {
                    events += "open"
                },
                onDismiss = {
                    events += "close"
                },
            )
        }
        compose.onNodeWithText(text(Res.string.start_camera)).performClick()
        compose.onNodeWithText(text(Res.string.camera_unavailable)).assertExists()
        compose.onNodeWithText(text(Res.string.open_image)).performClick()
        compose.onNodeWithText(text(Res.string.cancel)).performClick()
        compose.runOnIdle {
            assertEquals(listOf("open", "close"), events)
        }
    }
}

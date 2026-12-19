package com.orionst.homebookkeeper.feature.sync.presentation

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.orionst.homebookkeeper.api.books.Book
import com.orionst.homebookkeeper.common.ActionState
import com.orionst.homebookkeeper.feature.sync.domain.Change
import com.orionst.homebookkeeper.feature.sync.domain.Conflict
import com.orionst.homebookkeeper.feature.sync.domain.Field
import com.orionst.homebookkeeper.feature.sync.resources.Res
import com.orionst.homebookkeeper.feature.sync.resources.confirm
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule

class ConflictPanelTest {
    @get:Rule val compose = createComposeRule()

    private fun text(resource: StringResource) = runBlocking {
        getString(resource)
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
}

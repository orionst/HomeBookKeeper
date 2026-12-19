package com.orionst.homebookkeeper.feature.family.presentation

import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.orionst.homebookkeeper.common.ActionState
import com.orionst.homebookkeeper.feature.family.domain.Family
import com.orionst.homebookkeeper.feature.family.domain.Member
import com.orionst.homebookkeeper.feature.family.resources.Res
import com.orionst.homebookkeeper.feature.family.resources.remove_member
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.cancel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule

class FamilyPanelTest {
    @get:Rule val compose = createComposeRule()

    private fun text(resource: StringResource) = runBlocking {
        getString(resource)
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
        compose.onNodeWithText(text(MessagesRes.string.cancel)).performClick()
        compose.runOnIdle {
            assertNull(removed)
        }
        compose.onNode(remove).performClick()
        compose.onNode(remove and hasAnyAncestor(isDialog())).performClick()
        compose.runOnIdle {
            assertEquals(member, removed)
        }
    }
}

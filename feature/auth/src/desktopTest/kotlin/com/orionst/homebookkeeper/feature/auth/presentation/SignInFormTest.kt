package com.orionst.homebookkeeper.feature.auth.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.orionst.homebookkeeper.feature.auth.resources.Res
import com.orionst.homebookkeeper.feature.auth.resources.hide_password
import com.orionst.homebookkeeper.feature.auth.resources.show_password
import com.orionst.homebookkeeper.feature.auth.resources.signin
import com.orionst.homebookkeeper.feature.auth.resources.signup
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.reset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule

class SignInFormTest {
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
        compose.onNodeWithText(text(MessagesRes.string.reset)).performClick()
        compose.runOnIdle {
            assertEquals("test@example.org" to "passphrase", credentials)
            assertEquals("test@example.org", reset)
            busy.value = true
        }
        compose.onNodeWithText(text(Res.string.signup)).assertIsNotEnabled()
    }
}

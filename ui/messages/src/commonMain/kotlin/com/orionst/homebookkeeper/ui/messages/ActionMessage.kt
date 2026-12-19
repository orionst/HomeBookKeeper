package com.orionst.homebookkeeper.ui.messages

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.orionst.homebookkeeper.common.ActionState
import com.orionst.homebookkeeper.common.Problem
import com.orionst.homebookkeeper.ui.messages.resources.Res
import com.orionst.homebookkeeper.ui.messages.resources.access_problem
import com.orionst.homebookkeeper.ui.messages.resources.credential_problem
import com.orionst.homebookkeeper.ui.messages.resources.invalid_problem
import com.orionst.homebookkeeper.ui.messages.resources.offline
import com.orionst.homebookkeeper.ui.messages.resources.quota_problem
import com.orionst.homebookkeeper.ui.messages.resources.sent
import com.orionst.homebookkeeper.ui.messages.resources.session_problem
import com.orionst.homebookkeeper.ui.messages.resources.storage_problem
import com.orionst.homebookkeeper.ui.messages.resources.unexpected_problem
import com.orionst.homebookkeeper.ui.messages.resources.verification
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

fun Problem.message() = when (this) {
    Problem.Access -> Res.string.access_problem
    Problem.Credentials -> Res.string.credential_problem
    Problem.Invalid -> Res.string.invalid_problem
    Problem.Storage -> Res.string.storage_problem
    Problem.Session -> Res.string.session_problem
    Problem.Offline -> Res.string.offline
    Problem.Limit -> Res.string.quota_problem
    Problem.Unverified -> Res.string.verification
    Problem.Other -> Res.string.unexpected_problem
}

@Composable
fun ActionMessage(
    state: ActionState,
    modifier: Modifier = Modifier,
    successMessage: StringResource = Res.string.sent,
) {
    val statusModifier = modifier.semantics {
        liveRegion = LiveRegionMode.Polite
    }
    val error = state.error

    when {
        state.busy -> {
            LinearProgressIndicator(modifier)
        }

        error != null -> {
            Text(
                text = stringResource(resource = error.message()),
                modifier = statusModifier,
                color = MaterialTheme.colorScheme.error,
            )
        }

        state.sent -> {
            Text(text = stringResource(successMessage), modifier = statusModifier)
        }
    }
}

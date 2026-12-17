package com.orionst.homebookkeeper.core.presentation

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.resources.Res
import com.orionst.homebookkeeper.resources.access_problem
import com.orionst.homebookkeeper.resources.credential_problem
import com.orionst.homebookkeeper.resources.invalid_problem
import com.orionst.homebookkeeper.resources.offline
import com.orionst.homebookkeeper.resources.quota_problem
import com.orionst.homebookkeeper.resources.sent
import com.orionst.homebookkeeper.resources.session_problem
import com.orionst.homebookkeeper.resources.storage_problem
import com.orionst.homebookkeeper.resources.unexpected_problem
import com.orionst.homebookkeeper.resources.verification
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal fun Problem.message() = when (this) {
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
internal fun ActionMessage(
    state: ActionState,
    modifier: Modifier = Modifier,
    successMessage: StringResource = Res.string.sent,
) {
    val statusModifier = modifier.semantics {
        liveRegion = LiveRegionMode.Polite
    }

    when {
        state.busy -> {
            LinearProgressIndicator(modifier)
        }

        state.error != null -> {
            Text(
                text = stringResource(resource = state.error.message()),
                modifier = statusModifier,
                color = MaterialTheme.colorScheme.error,
            )
        }

        state.sent -> {
            Text(text = stringResource(successMessage), modifier = statusModifier)
        }
    }
}

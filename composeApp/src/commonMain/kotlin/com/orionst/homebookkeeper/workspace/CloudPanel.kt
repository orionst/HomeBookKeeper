package com.orionst.homebookkeeper.workspace

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orionst.homebookkeeper.common.Problem
import com.orionst.homebookkeeper.feature.auth.presentation.AuthViewModel
import com.orionst.homebookkeeper.feature.auth.presentation.SignInForm
import com.orionst.homebookkeeper.feature.family.presentation.FamilyPanel
import com.orionst.homebookkeeper.feature.family.presentation.FamilyViewModel
import com.orionst.homebookkeeper.feature.sync.domain.Conflict
import com.orionst.homebookkeeper.feature.sync.domain.Status
import com.orionst.homebookkeeper.feature.sync.domain.SyncState
import com.orionst.homebookkeeper.feature.sync.presentation.ConflictPanel
import com.orionst.homebookkeeper.feature.sync.presentation.SyncViewModel
import com.orionst.homebookkeeper.resources.Res
import com.orionst.homebookkeeper.resources.local_mode
import com.orionst.homebookkeeper.resources.pending_count
import com.orionst.homebookkeeper.resources.profile
import com.orionst.homebookkeeper.resources.signout
import com.orionst.homebookkeeper.resources.sync_error
import com.orionst.homebookkeeper.resources.sync_now
import com.orionst.homebookkeeper.resources.sync_status_synced
import com.orionst.homebookkeeper.resources.sync_time
import com.orionst.homebookkeeper.resources.syncing
import com.orionst.homebookkeeper.resources.verify
import com.orionst.homebookkeeper.ui.messages.ActionMessage
import com.orionst.homebookkeeper.ui.messages.message
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.close
import com.orionst.homebookkeeper.ui.messages.resources.conflicts
import com.orionst.homebookkeeper.ui.messages.resources.email
import com.orionst.homebookkeeper.ui.messages.resources.offline
import com.orionst.homebookkeeper.ui.messages.resources.password
import com.orionst.homebookkeeper.ui.messages.resources.refresh
import com.orionst.homebookkeeper.ui.messages.resources.reset
import com.orionst.homebookkeeper.ui.messages.resources.verification
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource

@Composable
private fun syncStatus(state: SyncState): String = when (state.status) {
    Status.LocalOnly -> stringResource(Res.string.local_mode)
    Status.Synced -> stringResource(Res.string.sync_status_synced)
    Status.Offline -> stringResource(MessagesRes.string.offline)
    Status.Pending -> stringResource(Res.string.pending_count, state.pending)
    Status.Syncing -> stringResource(Res.string.syncing)
    Status.Error -> stringResource(Res.string.sync_error)
    Status.Conflict -> stringResource(MessagesRes.string.conflicts)
}

@Composable
internal fun CloudPanel(
    auth: AuthViewModel,
    familyModel: FamilyViewModel,
    sync: SyncViewModel?,
    startupError: Problem?,
    modifier: Modifier = Modifier,
) {
    var opened by rememberSaveable {
        mutableStateOf(false)
    }
    val account by auth.account.collectAsStateWithLifecycle()
    val state = sync?.state?.collectAsStateWithLifecycle()?.value ?: SyncState()
    val status = syncStatus(state)
    SyncStatusBar(
        status,
        onOpenAccount = {
            opened = true
        },
        modifier = modifier,
    )

    if (opened) {
        val action by auth.action.collectAsStateWithLifecycle()
        val user = account
        AccountDialog(
            onDismiss = {
                opened = false
            }
        ) {
            startupError?.let {
                Text(stringResource(it.message()))
            }
            if (user == null) {
                SignInForm(
                    busy = action.busy,
                    onSignIn = { email, password ->
                        auth.login(email, password, register = false)
                    },
                    onRegister = { email, password ->
                        auth.login(email, password, register = true)
                    },
                    onResetPassword = auth::reset,
                )
            } else {
                Text(user.email)
                if (user.verified) {
                    val familyAction by familyModel.action.collectAsStateWithLifecycle()
                    val family by familyModel.family.collectAsStateWithLifecycle()
                    val invitations by familyModel.invitations.collectAsStateWithLifecycle()
                    LaunchedEffect(familyModel, user.uid) {
                        familyModel.refresh()
                    }
                    FamilyPanel(
                        userId = user.uid,
                        family = family,
                        invitations = invitations,
                        action = familyAction,
                        onCreate = familyModel::createFamily,
                        onRespond = familyModel::respondTo,
                        onInvite = familyModel::inviteMember,
                        onRemove = familyModel::removeMember,
                        onRefresh = familyModel::refresh,
                    )
                } else {
                    Text(stringResource(MessagesRes.string.verification))
                    Button(onClick = auth::verify, enabled = !action.busy) {
                        Text(stringResource(Res.string.verify))
                    }
                }
                TextButton(onClick = auth::logout, enabled = !action.busy) {
                    Text(stringResource(Res.string.signout))
                }
            }
            ActionMessage(action)
            if (sync != null) {
                SyncDetails(status, state, onSync = sync::syncNow)
                state.conflicts.firstOrNull()?.let { conflict ->
                    val resolution by sync.action.collectAsStateWithLifecycle()
                    ConflictPanel(
                        conflict,
                        resolution,
                        onResolve = {
                            sync.resolve(conflict, it)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncStatusBar(
    status: String,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accountLabel = stringResource(Res.string.profile)
    BoxWithConstraints(modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        val compact = maxWidth / LocalDensity.current.fontScale < 240.dp
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = status,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
            )
            if (compact) {
                IconButton(onClick = onOpenAccount) {
                    Icon(Icons.Rounded.AccountCircle, contentDescription = accountLabel)
                }
            } else {
                TextButton(onClick = onOpenAccount) {
                    Text(accountLabel)
                }
            }
        }
    }
}

@Composable
private fun AccountDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = modifier, shape = MaterialTheme.shapes.extraLarge) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    stringResource(Res.string.profile),
                    style = MaterialTheme.typography.titleLarge,
                )
                content()
                TextButton(onClick = onDismiss) {
                    Text(stringResource(MessagesRes.string.close))
                }
            }
        }
    }
}

@Composable
private fun SyncDetails(
    status: String,
    state: SyncState,
    onSync: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider()
        Text(status)
        Text(stringResource(Res.string.pending_count, state.pending))
        state.lastSuccess?.let {
            val timestamp = Instant.fromEpochMilliseconds(it).toString().take(19).replace('T', ' ')
            Text(stringResource(Res.string.sync_time, timestamp))
        }
        state.error?.let {
            Text(stringResource(it.message()))
        }
        Button(onClick = onSync) {
            Text(stringResource(Res.string.sync_now))
        }
    }
}

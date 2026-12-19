package com.orionst.homebookkeeper.feature.family.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.orionst.homebookkeeper.common.ActionState
import com.orionst.homebookkeeper.feature.family.domain.Family
import com.orionst.homebookkeeper.feature.family.domain.Invitation
import com.orionst.homebookkeeper.feature.family.domain.Member
import com.orionst.homebookkeeper.feature.family.resources.Res
import com.orionst.homebookkeeper.feature.family.resources.accept
import com.orionst.homebookkeeper.feature.family.resources.create_family
import com.orionst.homebookkeeper.feature.family.resources.family_name
import com.orionst.homebookkeeper.feature.family.resources.invite
import com.orionst.homebookkeeper.feature.family.resources.invited
import com.orionst.homebookkeeper.feature.family.resources.reject
import com.orionst.homebookkeeper.feature.family.resources.remove_member
import com.orionst.homebookkeeper.ui.messages.ActionMessage
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.cancel
import com.orionst.homebookkeeper.ui.messages.resources.email
import com.orionst.homebookkeeper.ui.messages.resources.local_note
import com.orionst.homebookkeeper.ui.messages.resources.owner
import com.orionst.homebookkeeper.ui.messages.resources.refresh
import org.jetbrains.compose.resources.stringResource

@Composable
fun FamilyPanel(
    userId: String,
    family: Family?,
    invitations: List<Invitation>,
    action: ActionState,
    onCreate: (String) -> Unit,
    onRespond: (Invitation, Boolean) -> Unit,
    onInvite: (String) -> Unit,
    onRemove: (Member) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (family == null) {
            Text(stringResource(MessagesRes.string.local_note))
            invitations.forEach { invitation ->
                key(invitation.id) {
                    Text(invitation.name, style = MaterialTheme.typography.titleMedium)
                    Row {
                        TextButton(
                            onClick = {
                                onRespond(invitation, true)
                            },
                            enabled = !action.busy,
                        ) {
                            Text(stringResource(Res.string.accept))
                        }
                        TextButton(
                            onClick = {
                                onRespond(invitation, false)
                            },
                            enabled = !action.busy,
                        ) {
                            Text(stringResource(Res.string.reject))
                        }
                    }
                }
            }
            var name by
                rememberSaveable(userId) {
                    mutableStateOf("")
                }
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                },
                label = {
                    Text(stringResource(Res.string.family_name))
                },
            )
            Button(
                onClick = {
                    onCreate(name)
                },
                enabled = !action.busy && name.isNotBlank(),
            ) {
                Text(stringResource(Res.string.create_family))
            }
        } else {
            val isOwner = family.isOwner(userId)
            Text(family.name, style = MaterialTheme.typography.titleMedium)
            family.members.forEach { member ->
                key(member.uid) {
                    Text(member.email)
                    if (family.isOwner(member.uid)) {
                        Text(stringResource(MessagesRes.string.owner))
                    } else if (isOwner) {
                        RemoveMemberButton(
                            email = member.email,
                            enabled = !action.busy,
                            onConfirm = {
                                onRemove(member)
                            },
                        )
                    }
                }
            }
            if (isOwner) {
                var email by
                    rememberSaveable(userId, family.id) {
                        mutableStateOf("")
                    }
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    label = {
                        Text(stringResource(MessagesRes.string.email))
                    },
                )
                Button(
                    onClick = {
                        onInvite(email)
                        email = ""
                    },
                    enabled = email.isNotBlank() && !action.busy,
                ) {
                    Text(stringResource(Res.string.invite))
                }
            }
        }
        ActionMessage(action, successMessage = Res.string.invited)
        TextButton(onClick = onRefresh, enabled = !action.busy) {
            Text(stringResource(MessagesRes.string.refresh))
        }
    }
}

@Composable
private fun RemoveMemberButton(
    email: String,
    enabled: Boolean,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirming by
        remember(email) {
            mutableStateOf(false)
        }
    TextButton(
        onClick = {
            confirming = true
        },
        modifier = modifier,
        enabled = enabled,
    ) {
        Text(stringResource(Res.string.remove_member))
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = {
                confirming = false
            },
            title = {
                Text(stringResource(Res.string.remove_member))
            },
            text = {
                Text(email)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirming = false
                        onConfirm()
                    },
                    enabled = enabled,
                ) {
                    Text(stringResource(Res.string.remove_member))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirming = false
                    }
                ) {
                    Text(stringResource(MessagesRes.string.cancel))
                }
            },
        )
    }
}

package com.orionst.homebookkeeper.feature.sync.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orionst.homebookkeeper.common.ActionState
import com.orionst.homebookkeeper.feature.sync.domain.Conflict
import com.orionst.homebookkeeper.feature.sync.domain.Field
import com.orionst.homebookkeeper.feature.sync.resources.Res
import com.orionst.homebookkeeper.feature.sync.resources.confirm
import com.orionst.homebookkeeper.feature.sync.resources.mine
import com.orionst.homebookkeeper.feature.sync.resources.removed
import com.orionst.homebookkeeper.feature.sync.resources.theirs
import com.orionst.homebookkeeper.feature.sync.resources.version
import com.orionst.homebookkeeper.ui.messages.ActionMessage
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.book_description
import com.orionst.homebookkeeper.ui.messages.resources.book_title
import com.orionst.homebookkeeper.ui.messages.resources.cabinet
import com.orionst.homebookkeeper.ui.messages.resources.conflicts
import com.orionst.homebookkeeper.ui.messages.resources.row
import com.orionst.homebookkeeper.ui.messages.resources.shelf
import org.jetbrains.compose.resources.stringResource

@Composable
fun ConflictPanel(
    item: Conflict,
    action: ActionState,
    onResolve: (Set<Field>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selected by
        remember(item) {
            mutableStateOf<Map<Field, Boolean>>(emptyMap())
        }
    val fields = remember(item) {
        item.fields
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(MessagesRes.string.conflicts), style = MaterialTheme.typography.titleMedium)
        Text(item.local.book.title)
        for (field in fields) {
            Text(
                stringResource(
                    when (field) {
                        Field.Title -> MessagesRes.string.book_title
                        Field.Description -> MessagesRes.string.book_description
                        Field.Cabinet -> MessagesRes.string.cabinet
                        Field.Shelf -> MessagesRes.string.shelf
                        Field.Row -> MessagesRes.string.row
                        Field.Deletion -> Res.string.version
                    }
                )
            )
            for (remote in listOf(false, true)) {
                val change = if (remote) item.remote else item.local
                val value = with(change.book) {
                    when (field) {
                        Field.Title -> title
                        Field.Description -> description
                        Field.Cabinet -> cabinet
                        Field.Shelf -> shelf
                        Field.Row -> row
                        Field.Deletion -> {
                            if (change.deleted) {
                                stringResource(Res.string.removed)
                            } else {
                                listOf(title, description, cabinet, shelf, row)
                                    .joinToString(" · ")
                            }
                        }
                    }
                }
                val side = stringResource(if (remote) Res.string.theirs else Res.string.mine)
                FilterChip(
                    selected[field] == remote,
                    onClick = {
                        selected = selected + (field to remote)
                    },
                    label = {
                        Text("$side · $value")
                    },
                )
            }
        }
        ActionMessage(action)
        Button(
            enabled = selected.keys == fields && !action.busy,
            onClick = {
                onResolve(
                    selected
                        .filterValues {
                            it
                        }
                        .keys
                )
            },
        ) {
            Text(stringResource(Res.string.confirm))
        }
    }
}

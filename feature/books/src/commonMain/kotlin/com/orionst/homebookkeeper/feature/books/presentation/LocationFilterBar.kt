package com.orionst.homebookkeeper.feature.books.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orionst.homebookkeeper.feature.books.resources.Res
import com.orionst.homebookkeeper.feature.books.resources.all_cabinets
import com.orionst.homebookkeeper.feature.books.resources.all_rows
import com.orionst.homebookkeeper.feature.books.resources.all_shelves
import com.orionst.homebookkeeper.feature.books.resources.clear_filters
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.cabinet
import com.orionst.homebookkeeper.ui.messages.resources.row
import com.orionst.homebookkeeper.ui.messages.resources.shelf
import org.jetbrains.compose.resources.stringResource

@Composable
fun LocationFilterBar(
    selectedCabinet: String?,
    selectedShelf: String?,
    selectedRow: String?,
    availableCabinets: List<String>,
    availableShelves: List<String>,
    availableRows: List<String>,
    onCabinetFilterChange: (String?) -> Unit,
    onShelfFilterChange: (String?) -> Unit,
    onRowFilterChange: (String?) -> Unit,
    onClearFilters: () -> Unit,
    isFilterActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val hasFilters = availableCabinets.isNotEmpty() ||
        availableShelves.isNotEmpty() ||
        availableRows.isNotEmpty() ||
        isFilterActive

    if (hasFilters) {
        FlowRow(
            modifier = modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LocationFilter(
                label = stringResource(MessagesRes.string.cabinet),
                allLabel = stringResource(Res.string.all_cabinets),
                selection = selectedCabinet,
                options = availableCabinets,
                onSelectionChange = onCabinetFilterChange,
            )
            LocationFilter(
                label = stringResource(MessagesRes.string.shelf),
                allLabel = stringResource(Res.string.all_shelves),
                selection = selectedShelf,
                options = availableShelves,
                onSelectionChange = onShelfFilterChange,
            )
            LocationFilter(
                label = stringResource(MessagesRes.string.row),
                allLabel = stringResource(Res.string.all_rows),
                selection = selectedRow,
                options = availableRows,
                onSelectionChange = onRowFilterChange,
            )

            if (isFilterActive) {
                InputChip(
                    selected = false,
                    onClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        onClearFilters()
                    },
                    label = {
                        Text(stringResource(Res.string.clear_filters))
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = null,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun LocationFilter(
    label: String,
    allLabel: String,
    selection: String?,
    options: List<String>,
    onSelectionChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isNotEmpty() || selection != null) {
        var expanded by remember {
            mutableStateOf(false)
        }
        val focusManager = LocalFocusManager.current
        val keyboard = LocalSoftwareKeyboardController.current
        val selected = !selection.isNullOrBlank()

        fun select(value: String?) {
            expanded = false
            onSelectionChange(value)
        }

        Box(modifier.widthIn(max = 240.dp)) {
            FilterChip(
                selected = selected,
                onClick = {
                    focusManager.clearFocus()
                    keyboard?.hide()
                    expanded = true
                },
                label = {
                    Text(
                        text = if (selected) "$label: $selection" else allLabel,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                trailingIcon = {
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                },
            ) {
                DropdownMenuItem(
                    text = {
                        Text(allLabel)
                    },
                    onClick = {
                        select(null)
                    },
                )
                options.forEach { value ->
                    DropdownMenuItem(
                        text = {
                            Text(value)
                        },
                        onClick = {
                            select(value)
                        },
                    )
                }
            }
        }
    }
}

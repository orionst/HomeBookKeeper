package com.orionst.homebookkeeper.feature.books.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.orionst.homebookkeeper.core.uikit.HomeBookKeeperTheme
import com.orionst.homebookkeeper.feature.books.resources.Res
import com.orionst.homebookkeeper.feature.books.resources.add_book_title
import com.orionst.homebookkeeper.feature.books.resources.back
import com.orionst.homebookkeeper.feature.books.resources.book_description_hint
import com.orionst.homebookkeeper.feature.books.resources.book_photo_number
import com.orionst.homebookkeeper.feature.books.resources.delete
import com.orionst.homebookkeeper.feature.books.resources.delete_dialog_message
import com.orionst.homebookkeeper.feature.books.resources.delete_dialog_title
import com.orionst.homebookkeeper.feature.books.resources.deleting_book
import com.orionst.homebookkeeper.feature.books.resources.edit_book_title
import com.orionst.homebookkeeper.feature.books.resources.location_header
import com.orionst.homebookkeeper.feature.books.resources.photos_header
import com.orionst.homebookkeeper.feature.books.resources.remove_photo_number
import com.orionst.homebookkeeper.feature.books.resources.required_field
import com.orionst.homebookkeeper.feature.books.resources.save
import com.orionst.homebookkeeper.feature.books.resources.saving_book
import com.orionst.homebookkeeper.feature.books.resources.take_photo
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.ai_recognition
import com.orionst.homebookkeeper.ui.messages.resources.book_description
import com.orionst.homebookkeeper.ui.messages.resources.book_title
import com.orionst.homebookkeeper.ui.messages.resources.cabinet
import com.orionst.homebookkeeper.ui.messages.resources.cancel
import com.orionst.homebookkeeper.ui.messages.resources.close
import com.orionst.homebookkeeper.ui.messages.resources.row
import com.orionst.homebookkeeper.ui.messages.resources.shelf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun BookDetailPane(
    editorState: BookEditorUiState,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCabinetChange: (String) -> Unit,
    onShelfChange: (String) -> Unit,
    onRowChange: (String) -> Unit,
    onRemovePhoto: (String) -> Unit,
    onTakeClick: () -> Unit,
    onAiScannerClick: () -> Unit,
    onUseRecognizedTitle: (String) -> Unit,
    onUseRecognizedDescription: (String) -> Unit,
    onRetryScan: () -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDeleteDialog: () -> Unit,
    onBackClick: () -> Unit,
    showBackButton: Boolean,
    modifier: Modifier = Modifier,
    photo: BookPhotoContent,
    scanner: BookScannerContent? = null,
    snackbarHost: @Composable () -> Unit = {},
) {
    val titleError = editorState.titleError?.asString()
    val required = stringResource(Res.string.required_field)
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val titleFocus = remember {
        FocusRequester()
    }

    LaunchedEffect(editorState.id) {
        focusManager.clearFocus()
        keyboardController?.hide()
        scrollState.scrollTo(0)
    }

    Scaffold(
        modifier = modifier.fillMaxSize()
            .imePadding(),
        contentWindowInsets = WindowInsets.systemBars,
        snackbarHost = snackbarHost,
        topBar = {
            Surface {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(
                            start = 4.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 4.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(onClick = onBackClick, enabled = !editorState.isBusy) {
                        Icon(
                            imageVector = if (showBackButton) {
                                Icons.AutoMirrored.Rounded.ArrowBack
                            } else {
                                Icons.Rounded.Close
                            },
                            contentDescription = stringResource(
                                if (showBackButton) Res.string.back else MessagesRes.string.close
                            ),
                        )
                    }
                    Text(
                        text = stringResource(
                            if (editorState.isEditingExistingBook) {
                                Res.string.edit_book_title
                            } else {
                                Res.string.add_book_title
                            }
                        ),
                        modifier = Modifier.semantics {
                            heading()
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                EditorActions(
                    isEditingExistingBook = editorState.isEditingExistingBook,
                    isSaving = editorState.isSaving,
                    isDeleting = editorState.isDeleting,
                    onSaveClick = {
                        onSaveClick()
                        if (editorState.title.isBlank()) {
                            scope.launch {
                                scrollState.scrollTo(0)
                                titleFocus.requestFocus()
                                keyboardController?.hide()
                            }
                        } else {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }
                    },
                    onDeleteClick = onDeleteClick,
                    modifier = Modifier.navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = editorState.title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth()
                    .focusRequester(titleFocus)
                    .semantics {
                        stateDescription = required
                        if (titleError != null) {
                            error(titleError)
                        }
                    },
                readOnly = editorState.isBusy,
                label = {
                    Text(stringResource(MessagesRes.string.book_title))
                },
                isError = titleError != null,
                supportingText = {
                    if (titleError == null) {
                        Text(
                            text = required,
                            modifier = Modifier.clearAndSetSemantics {},
                        )
                    } else {
                        Text(
                            text = titleError,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        focusManager.moveFocus(FocusDirection.Next)
                    }
                ),
                shape = RoundedCornerShape(12.dp),
            )

            OutlinedTextField(
                value = editorState.description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                readOnly = editorState.isBusy,
                label = {
                    Text(stringResource(MessagesRes.string.book_description))
                },
                placeholder = {
                    Text(stringResource(Res.string.book_description_hint))
                },
                minLines = 3,
                maxLines = 5,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                ),
                shape = RoundedCornerShape(12.dp),
            )

            LocationCard(
                cabinet = editorState.cabinet,
                shelf = editorState.shelf,
                row = editorState.row,
                onCabinetChange = onCabinetChange,
                onShelfChange = onShelfChange,
                onRowChange = onRowChange,
                readOnly = editorState.isBusy,
            )

            BookPhotos(
                photoUrls = editorState.photoUrls,
                photo = photo,
                onRemovePhoto = onRemovePhoto,
                onTakeClick = onTakeClick,
                onAiScannerClick = onAiScannerClick,
                enabled = !editorState.isBusy,
            )

            scanner?.invoke(
                onUseRecognizedTitle,
                onUseRecognizedDescription,
                onRetryScan,
                !editorState.isBusy,
            )
        }
    }

    if (editorState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = {
                Text(text = stringResource(Res.string.delete_dialog_title))
            },
            text = {
                Text(text = stringResource(Res.string.delete_dialog_message, editorState.title))
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text(text = stringResource(Res.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteDialog) {
                    Text(text = stringResource(MessagesRes.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun EditorCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun LocationCard(
    cabinet: String,
    shelf: String,
    row: String,
    onCabinetChange: (String) -> Unit,
    onShelfChange: (String) -> Unit,
    onRowChange: (String) -> Unit,
    readOnly: Boolean,
    modifier: Modifier = Modifier,
) {
    EditorCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.location_header),
                modifier = Modifier.semantics {
                    heading()
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LocationField(
                value = cabinet,
                onValueChange = onCabinetChange,
                label = stringResource(MessagesRes.string.cabinet),
                readOnly = readOnly,
                modifier = Modifier.width(152.dp)
                    .weight(1f),
            )
            LocationField(
                value = shelf,
                onValueChange = onShelfChange,
                label = stringResource(MessagesRes.string.shelf),
                readOnly = readOnly,
                modifier = Modifier.width(152.dp)
                    .weight(1f),
            )
            LocationField(
                value = row,
                onValueChange = onRowChange,
                label = stringResource(MessagesRes.string.row),
                readOnly = readOnly,
                modifier = Modifier.width(152.dp)
                    .weight(1f),
                imeAction = ImeAction.Done,
            )
        }
    }
}

@Composable
private fun LocationField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    readOnly: Boolean,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        readOnly = readOnly,
        label = {
            Text(label)
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onNext = {
                focus.moveFocus(FocusDirection.Next)
            },
            onDone = {
                focus.clearFocus()
                keyboard?.hide()
            },
        ),
        shape = RoundedCornerShape(10.dp),
    )
}

@Composable
private fun BookPhotos(
    photo: BookPhotoContent,
    photoUrls: List<String>,
    onRemovePhoto: (String) -> Unit,
    onTakeClick: () -> Unit,
    onAiScannerClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    EditorCard(modifier) {
        Text(
            text = stringResource(Res.string.photos_header),
            modifier = Modifier.semantics {
                heading()
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (photoUrls.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(
                    photoUrls,
                    key = { _, photo ->
                        photo
                    },
                ) { index, photoUrl ->
                    Box(modifier = Modifier.size(80.dp)) {
                        photo(
                            photoUrl,
                            stringResource(Res.string.book_photo_number, index + 1),
                            Modifier.fillMaxSize()
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        IconButton(
                            onClick = {
                                onRemovePhoto(photoUrl)
                            },
                            modifier = Modifier.align(Alignment.TopEnd)
                                .size(48.dp),
                            enabled = enabled,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription =
                                    stringResource(Res.string.remove_photo_number, index + 1),
                                tint = MaterialTheme.colorScheme.onError,
                                modifier = Modifier.size(24.dp)
                                    .background(MaterialTheme.colorScheme.error, CircleShape)
                                    .padding(5.dp),
                            )
                        }
                    }
                }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            OutlinedButton(
                onClick = onTakeClick,
                enabled = enabled,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddAPhoto,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(Res.string.take_photo))
            }

            OutlinedButton(
                onClick = onAiScannerClick,
                enabled = enabled,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(MessagesRes.string.ai_recognition))
            }
        }
    }
}

@Composable
private fun EditorActions(
    isEditingExistingBook: Boolean,
    isSaving: Boolean,
    isDeleting: Boolean,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (isEditingExistingBook) {
            OutlinedButton(
                onClick = onDeleteClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                enabled = !isSaving && !isDeleting,
            ) {
                if (isDeleting) {
                    Text(stringResource(Res.string.deleting_book))
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(Res.string.delete))
                }
            }
        }

        Button(
            onClick = onSaveClick,
            modifier = Modifier.weight(1f),
            enabled = !isSaving && !isDeleting,
        ) {
            if (isSaving) {
                Text(stringResource(Res.string.saving_book))
            } else {
                Icon(
                    imageVector = Icons.Rounded.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(Res.string.save))
            }
        }
    }
}

@PreviewLightDark
@Composable
fun BookDetailPanePreview() {
    HomeBookKeeperTheme {
        BookDetailPane(
            editorState = BookEditorUiState(
                id = "1",
                title = "Clean Architecture",
                description = "A Craftsman's Guide to Software Structure and Design",
                cabinet = "Cabinet 1",
                shelf = "Shelf A",
                row = "Row 1",
            ),
            onTitleChange = {},
            onDescriptionChange = {},
            onCabinetChange = {},
            onShelfChange = {},
            onRowChange = {},
            onRemovePhoto = {},
            onTakeClick = {},
            onAiScannerClick = {},
            onUseRecognizedTitle = {},
            onUseRecognizedDescription = {},
            onRetryScan = {},
            onSaveClick = {},
            onDeleteClick = {},
            onConfirmDelete = {},
            onDismissDeleteDialog = {},
            onBackClick = {},
            showBackButton = true,
            photo = { _, _, _ -> },
        )
    }
}

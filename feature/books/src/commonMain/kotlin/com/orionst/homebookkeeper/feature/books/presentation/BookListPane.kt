package com.orionst.homebookkeeper.feature.books.presentation

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.orionst.homebookkeeper.api.books.Book
import com.orionst.homebookkeeper.core.uikit.HomeBookKeeperTheme
import com.orionst.homebookkeeper.feature.books.resources.Res
import com.orionst.homebookkeeper.feature.books.resources.add_book_title
import com.orionst.homebookkeeper.feature.books.resources.clear_search_query
import com.orionst.homebookkeeper.feature.books.resources.empty_library_title
import com.orionst.homebookkeeper.feature.books.resources.no_search_results
import com.orionst.homebookkeeper.feature.books.resources.reset_search_filters
import com.orionst.homebookkeeper.feature.books.resources.results_count
import com.orionst.homebookkeeper.feature.books.resources.search_placeholder
import org.jetbrains.compose.resources.stringResource

@Composable
fun BookListPane(
    uiState: BookListUiState,
    onSearchQueryChange: (String) -> Unit,
    onCabinetFilterChange: (String?) -> Unit,
    onShelfFilterChange: (String?) -> Unit,
    onRowFilterChange: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onClearLocationFilters: () -> Unit,
    onBookClick: (Book) -> Unit,
    onAddBookClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedBookId: String? = null,
    photo: BookPhotoContent,
    snackbarHost: @Composable () -> Unit = {},
) {
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        modifier = modifier.fillMaxSize()
            .imePadding()
            .focusable(),
        contentWindowInsets = WindowInsets.systemBars,
        snackbarHost = snackbarHost,
        bottomBar = {
            if (!uiState.isLoading) {
                Surface(tonalElevation = 3.dp) {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                onAddBookClick()
                            },
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Text(
                                text = stringResource(Res.string.add_book_title),
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding),
        ) {
            BookSearchField(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    item(key = "location-filters") {
                        LocationFilterBar(
                            selectedCabinet = uiState.selectedCabinet,
                            selectedShelf = uiState.selectedShelf,
                            selectedRow = uiState.selectedRow,
                            availableCabinets = uiState.availableCabinets,
                            availableShelves = uiState.availableShelves,
                            availableRows = uiState.availableRows,
                            onCabinetFilterChange = onCabinetFilterChange,
                            onShelfFilterChange = onShelfFilterChange,
                            onRowFilterChange = onRowFilterChange,
                            onClearFilters = onClearLocationFilters,
                            isFilterActive = uiState.hasLocationFilters,
                        )
                    }
                    if (uiState.books.isEmpty()) {
                        item(key = "empty-library") {
                            EmptyListContent(
                                isFilterActive = uiState.isFilterActive,
                                onClearFilters = onClearFilters,
                            )
                        }
                    } else {
                        item(key = "results-count") {
                            Text(
                                text = stringResource(Res.string.results_count, uiState.books.size),
                                modifier = Modifier.fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .semantics {
                                        liveRegion = LiveRegionMode.Polite
                                    },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        items(
                            items = uiState.books,
                            key = { book ->
                                "book-${book.id}"
                            },
                        ) { book ->
                            BookListItem(
                                book = book,
                                photo = photo,
                                isSelected = book.id == selectedBookId,
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    onBookClick(book)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val searchFocus = remember {
        FocusRequester()
    }
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth()
            .focusRequester(searchFocus),
        label = {
            Text(stringResource(Res.string.search_placeholder))
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = {
                        onQueryChange("")
                        searchFocus.requestFocus()
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = stringResource(Res.string.clear_search_query),
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Search,
        ),
        keyboardActions = KeyboardActions(
            onSearch = {
                focusManager.clearFocus()
                keyboardController?.hide()
            }
        ),
        shape = RoundedCornerShape(24.dp),
    )
}

@Composable
private fun EmptyListContent(
    isFilterActive: Boolean,
    onClearFilters: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(
                if (isFilterActive) Res.string.no_search_results else Res.string.empty_library_title
            ),
            modifier = Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        if (isFilterActive) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(onClick = onClearFilters) {
                Text(text = stringResource(Res.string.reset_search_filters))
            }
        }
    }
}

@PreviewLightDark
@Composable
fun BookListPanePreview() {
    HomeBookKeeperTheme {
        BookListPane(
            uiState = BookListUiState(
                books = listOf(
                    Book(
                        title = "Clean Architecture",
                        cabinet = "Cab 1",
                        shelf = "Shelf A",
                        row = "Row 1",
                    ),
                    Book(
                        title = "Design Patterns",
                        cabinet = "Cab 2",
                        shelf = "Shelf B",
                        row = "Row 2",
                    ),
                )
            ),
            onSearchQueryChange = {},
            onCabinetFilterChange = {},
            onShelfFilterChange = {},
            onRowFilterChange = {},
            onClearFilters = {},
            onClearLocationFilters = {},
            onBookClick = {},
            onAddBookClick = {},
            photo = { _, _, _ -> },
        )
    }
}

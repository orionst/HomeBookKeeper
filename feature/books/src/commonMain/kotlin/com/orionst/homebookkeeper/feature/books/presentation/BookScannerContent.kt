package com.orionst.homebookkeeper.feature.books.presentation

import androidx.compose.runtime.Composable

typealias BookScannerContent =
    @Composable (
        onUseTitle: (String) -> Unit,
        onUseDescription: (String) -> Unit,
        onRetry: () -> Unit,
        enabled: Boolean,
    ) -> Unit

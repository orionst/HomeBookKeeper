package com.orionst.homebookkeeper.feature.books.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

typealias BookPhotoContent =
    @Composable (reference: String, description: String?, modifier: Modifier) -> Unit

@Composable
internal fun Cover(
    uri: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    if (uri == null) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.BrokenImage, contentDescription)
        }
    } else {
        AsyncImage(uri, contentDescription, modifier, contentScale = ContentScale.Crop)
    }
}

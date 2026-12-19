package com.orionst.homebookkeeper.feature.books.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.orionst.homebookkeeper.api.books.Book
import com.orionst.homebookkeeper.core.uikit.HomeBookKeeperTheme
import com.orionst.homebookkeeper.feature.books.resources.Res
import com.orionst.homebookkeeper.feature.books.resources.unspecified_location
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.cabinet
import com.orionst.homebookkeeper.ui.messages.resources.row
import com.orionst.homebookkeeper.ui.messages.resources.shelf
import org.jetbrains.compose.resources.stringResource

@Composable
fun BookListItem(
    book: Book,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    photo: BookPhotoContent,
) {
    val cabinetLabel = stringResource(MessagesRes.string.cabinet)
    val shelfLabel = stringResource(MessagesRes.string.shelf)
    val rowLabel = stringResource(MessagesRes.string.row)
    val unspecifiedLabel = stringResource(Res.string.unspecified_location)

    val locationText = book.location.formatDisplayString(
        cabinetLabel = cabinetLabel,
        shelfLabel = shelfLabel,
        rowLabel = rowLabel,
        unspecifiedLabel = unspecifiedLabel,
    )

    Card(
        modifier = modifier.fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .selectable(selected = isSelected, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Book Thumbnail Image or Fallback Icon
            val firstPhoto = book.photoUrls.firstOrNull()
            Box(
                modifier = Modifier.size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                if (!firstPhoto.isNullOrBlank()) {
                    photo(firstPhoto, null, Modifier.size(64.dp))
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (book.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = book.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Location Tag
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = locationText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun BookListItemPreview() {
    HomeBookKeeperTheme {
        Column {
            BookListItem(
                book = Book(
                    title = "War and Peace",
                    description = "Epic novel by Leo Tolstoy describing Russian society " +
                        "during Napoleonic era.",
                    cabinet = "Cabinet 1",
                    shelf = "Shelf 3",
                    row = "Front Row",
                ),
                isSelected = false,
                onClick = {},
                photo = { _, _, _ -> },
            )
            BookListItem(
                book = Book(
                    title = "1984",
                    description = "Dystopian social science fiction novel by George Orwell.",
                    cabinet = "Cabinet 2",
                    shelf = "Shelf 1",
                    row = "Back Row",
                ),
                isSelected = true,
                onClick = {},
                photo = { _, _, _ -> },
            )
        }
    }
}

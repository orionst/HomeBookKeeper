package com.orionst.homebookkeeper.feature.books.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.orionst.homebookkeeper.api.books.Book
import kotlin.test.Test
import org.junit.Rule

class BookListItemTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun selectedBookIsExposedToAccessibility() {
        val book = Book(title = "Selected book")
        val selected = mutableStateOf(false)
        compose.setContent {
            BookListItem(
                book,
                selected.value,
                onClick = {
                    selected.value = true
                },
                photo = { _, _, _ -> },
            )
        }
        val item = compose.onNodeWithText(book.title)
        item.assertIsNotSelected().performClick()
        item.assertIsSelected()
    }
}

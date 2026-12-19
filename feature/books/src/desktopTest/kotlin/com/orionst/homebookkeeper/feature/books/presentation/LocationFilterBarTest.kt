package com.orionst.homebookkeeper.feature.books.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.orionst.homebookkeeper.feature.books.resources.Res
import com.orionst.homebookkeeper.feature.books.resources.all_shelves
import com.orionst.homebookkeeper.feature.books.resources.clear_filters
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule

class LocationFilterBarTest {
    @get:Rule val compose = createComposeRule()

    private fun text(resource: StringResource) = runBlocking {
        getString(resource)
    }

    @Test
    fun shelfChangeAndResetAreIndependentOfOtherFilters() {
        val shelf = mutableStateOf<String?>(null)
        compose.setContent {
            LocationFilterBar(
                selectedCabinet = null,
                selectedShelf = shelf.value,
                selectedRow = null,
                availableCabinets = listOf("A"),
                availableShelves = listOf("B"),
                availableRows = listOf("C"),
                onCabinetFilterChange = {
                    error("Unexpected cabinet change")
                },
                onShelfFilterChange = {
                    shelf.value = it
                },
                onRowFilterChange = {
                    error("Unexpected row change")
                },
                onClearFilters = {
                    shelf.value = null
                },
                isFilterActive = shelf.value != null,
            )
        }
        compose.onNodeWithText(text(Res.string.all_shelves)).performClick()
        compose.onNodeWithText("B").performClick()
        compose.runOnIdle {
            assertEquals("B", shelf.value)
        }
        compose.onNodeWithText(text(Res.string.clear_filters)).performClick()
        compose.runOnIdle {
            assertNull(shelf.value)
        }
    }
}

package com.orionst.homebookkeeper.feature.books.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BookModelTest {

    @Test
    fun `test Book default values and location mapping`() {
        val book = Book(
            title = "Clean Code",
            description = "A Handbook of Agile Software Craftsmanship",
            cabinet = "Cabinet 1",
            shelf = "Shelf A",
            row = "Row 2",
        )

        assertNotNull(book.id)
        assertTrue(book.id.isNotBlank())
        assertEquals("Clean Code", book.title)
        assertEquals("Cabinet 1", book.cabinet)
        assertEquals("Shelf A", book.shelf)
        assertEquals("Row 2", book.row)

        val loc = book.location
        assertEquals("Cabinet 1", loc.cabinet)
        assertEquals("Shelf A", loc.shelf)
        assertEquals("Row 2", loc.row)
        assertTrue(loc.isSpecified)
    }
}

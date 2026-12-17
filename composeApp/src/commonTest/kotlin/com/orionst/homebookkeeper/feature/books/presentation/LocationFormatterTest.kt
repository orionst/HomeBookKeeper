package com.orionst.homebookkeeper.feature.books.presentation

import com.orionst.homebookkeeper.feature.books.domain.model.Location
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocationFormatterTest {
    @Test
    fun `test Location formatting`() {
        val emptyLoc = Location()
        assertFalse(emptyLoc.isSpecified)
        assertEquals("Unspecified", emptyLoc.formatDisplayString())

        val partialLoc = Location(cabinet = "Cabinet X")
        assertTrue(partialLoc.isSpecified)
        assertEquals("Cabinet: Cabinet X", partialLoc.formatDisplayString())

        val fullLoc = Location(cabinet = "Cab 1", shelf = "Shelf 2", row = "Row 3")
        assertEquals("Cabinet: Cab 1, Shelf: Shelf 2, Row: Row 3", fullLoc.formatDisplayString())
    }
}

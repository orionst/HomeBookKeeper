package com.orionst.homebookkeeper.feature.sync.domain

import com.orionst.homebookkeeper.api.books.Book
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MergeTest {
    private val book = Book(title = "Original", photoUrls = listOf("a", "b"))
    private val base = Change(book)

    @Test
    fun independentEditsAndRemovals() {
        val local = Change(book.copy(shelf = "1", photoUrls = listOf("a", "c")))
        val remote = Change(book.copy(title = "Cloud", photoUrls = listOf("a", "b", "d")))
        val merged = mergeBooks(base, local, remote)
        assertTrue(merged.conflicts.isEmpty())
        assertEquals("Cloud", merged.change.book.title)
        assertEquals("1", merged.change.book.shelf)
        assertEquals(listOf("a", "d", "c"), merged.change.book.photoUrls)
    }

    @Test
    fun deleteVersusEditRequiresChoice() {
        val deleted = Change(book, deleted = true)
        val edited = Change(book.copy(title = "New title"))
        assertEquals(setOf(Field.Deletion), mergeBooks(base, edited, deleted).conflicts)
        assertEquals(deleted, mergeBooks(base, edited, deleted, setOf(Field.Deletion)).change)
        assertEquals(edited, mergeBooks(base, edited, deleted).change)
        assertEquals(deleted, mergeBooks(base, base, deleted).change)
    }

    @Test
    fun choicesOnlyAffectContestedFields() {
        val local = Change(book.copy(cabinet = "1", title = "A", description = "Added"))
        val remote = Change(book.copy(cabinet = "2", title = "B"))
        val result = mergeBooks(base, local, remote, setOf(Field.Title))
        assertEquals(setOf(Field.Title, Field.Cabinet), result.conflicts)
        assertEquals(local.book.copy(title = "B"), result.change.book)
    }
}

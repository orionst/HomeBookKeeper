package com.orionst.homebookkeeper

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.core.network.FirebaseConfig
import com.orionst.homebookkeeper.core.network.FirebaseHttp
import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.sync.domain.Change
import com.orionst.homebookkeeper.feature.sync.domain.Field
import com.orionst.homebookkeeper.feature.sync.domain.mergeBooks
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class SyncTest {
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

    @Test
    fun distinguishQuotaFromPermissionAndTransientErrors() = runTest {
        for ((code, problem) in
            listOf(403 to Problem.Access, 429 to Problem.Limit, 503 to Problem.Offline)) {
            HttpClient(
                    MockEngine {
                        respond("{}", HttpStatusCode.fromValue(code))
                    }
                )
                .use { client ->
                    val error = assertFailsWith<LibraryFailure> {
                        FirebaseHttp(FirebaseConfig(), client)
                            .request("https://example.invalid")
                    }
                    assertEquals(problem, error.problem)
                }
        }
    }
}

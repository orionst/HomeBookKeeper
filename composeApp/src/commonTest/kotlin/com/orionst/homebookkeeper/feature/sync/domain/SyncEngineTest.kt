package com.orionst.homebookkeeper.feature.sync.domain

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.feature.books.domain.model.Book
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest

class SyncEngineTest {
    private val book = Book(title = "Atlas", photoUrls = listOf("cover"))
    private val draft = OutgoingChange(Change(book), "first", null)
    private val store = InMemoryQueue(draft)
    private val remote = RecordingRemote()

    private fun engine(
        upload: suspend (String) -> Unit = {},
        checkAccess: suspend () -> Unit = {},
    ) = SyncEngine(store, remote, upload, checkAccess, schedule = {})

    @Test
    fun editDuringUploadSupersedesTheQueuedBook() = runTest {
        val sync = engine(
            upload = { id ->
                assertEquals("cover", id)
                store.pending = draft.copy(operation = "second")
            }
        )
        sync.synchronize()
        assertTrue(remote.published.isEmpty())
        assertEquals(Status.Pending, sync.state.value.status)
        assertEquals(1, sync.state.value.pending)
    }

    @Test
    fun deletionSkipsPhotosAndPullsAfterPublishing() = runTest {
        val deletion = draft.copy(change = Change(book, deleted = true))
        store.pending = deletion
        val sync = engine(
            upload = {
                fail("A deleted book needs no upload")
            }
        )
        sync.synchronize()
        assertEquals(listOf(deletion), remote.published)
        assertEquals(2, remote.reads)
    }

    @Test
    fun deniedAccessPreventsReadingOrPublishingBooks() = runTest {
        val sync = engine(
            checkAccess = {
                throw LibraryFailure(Problem.Access)
            }
        )
        sync.synchronize()
        assertEquals(Problem.Access, sync.state.value.error)
        assertEquals(0, remote.reads)
        assertTrue(remote.published.isEmpty())
    }

    @Test
    fun cancellationLeavesDraftPendingForNextRun() = runTest {
        val sync = engine(
            upload = {
                throw CancellationException()
            }
        )
        assertFailsWith<CancellationException> {
            sync.synchronize()
        }
        assertEquals(Status.Pending, sync.state.value.status)
        assertNull(sync.state.value.error)
        assertEquals(draft, store.pending)
        assertTrue(remote.published.isEmpty())
    }

    private class InMemoryQueue(var pending: OutgoingChange) : SyncStore {
        override suspend fun position(): SyncPosition? = null

        override suspend fun receive(revision: IncomingRevision) = error("Unexpected revision")

        override suspend fun outbox() = listOf(pending)

        override suspend fun isCurrent(entry: OutgoingChange) = entry.operation == pending.operation

        override suspend fun pendingCount() = 1

        override suspend fun conflicts() = emptyList<Conflict>()

        override suspend fun resolve(conflict: Conflict, preferRemote: Set<Field>) =
            error("No conflict")
    }

    private class RecordingRemote : RemoteBooks {
        val published = mutableListOf<OutgoingChange>()
        var reads = 0

        override suspend fun page(after: SyncPosition?, size: Int): List<IncomingRevision> {
            reads++
            return emptyList()
        }

        override suspend fun publish(entry: OutgoingChange) {
            published += entry
        }
    }
}

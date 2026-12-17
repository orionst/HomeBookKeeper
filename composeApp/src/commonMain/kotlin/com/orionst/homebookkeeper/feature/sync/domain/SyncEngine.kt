package com.orionst.homebookkeeper.feature.sync.domain

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val PAGE_SIZE = 100

internal class SyncEngine(
    private val store: SyncStore,
    private val remote: RemoteBooks,
    private val uploadPhoto: suspend (String) -> Unit,
    private val checkAccess: suspend () -> Unit,
    private val schedule: () -> Unit,
) : SyncCoordinator {
    private val mutex = Mutex()
    private val current = MutableStateFlow(SyncState(Status.Pending))
    override val state = current.asStateFlow()

    fun changed() {
        current.update {
            it.copy(status = Status.Pending)
        }
        schedule()
    }

    override suspend fun resolve(conflict: Conflict, preferRemote: Set<Field>) {
        store.resolve(conflict, preferRemote)
        changed()
    }

    override suspend fun synchronize() = mutex.withLock {
        current.update {
            it.copy(status = Status.Syncing, error = null)
        }
        try {
            val problem = exchange()
            updateStatus(problem)
        } finally {
            // Lifecycle cancellation can interrupt the exchange or the local status queries.
            current.update {
                if (it.status == Status.Syncing) it.copy(status = Status.Pending) else it
            }
        }
    }

    private suspend fun exchange(): Problem? = try {
        checkAccess()
        pull()
        if (push()) pull()
        null
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: LibraryFailure) {
        failure.problem
    } catch (_: Exception) {
        Problem.Other
    }

    private suspend fun updateStatus(problem: Problem?) {
        val conflicts = store.conflicts()
        val count = store.pendingCount()

        val status = when {
            problem == Problem.Offline -> Status.Offline
            problem != null -> Status.Error
            conflicts.isNotEmpty() -> Status.Conflict
            count > 0 -> Status.Pending
            else -> Status.Synced
        }
        val last = if (status == Status.Synced) {
            Clock.System.now().toEpochMilliseconds()
        } else {
            current.value.lastSuccess
        }

        current.value = SyncState(status, count, conflicts, problem, last)
    }

    private suspend fun pull() {
        do {
            val page = remote.page(after = store.position(), size = PAGE_SIZE)
            for (revision in page) {
                store.receive(revision)
            }
        } while (page.size == PAGE_SIZE)
    }

    private suspend fun push(): Boolean {
        var attempted = false
        for (entry in store.outbox()) {
            val change = entry.change
            if (!change.deleted)
                change.book.photoUrls.forEach {
                    uploadPhoto(it)
                }

            // A local edit during photo upload supersedes this queued operation.
            if (!store.isCurrent(entry)) continue
            attempted = true
            try {
                remote.publish(entry)
            } catch (failure: LibraryFailure) {
                // A competing commit invalidated our version. The next pull reconciles it.
                if (failure.problem != Problem.Invalid) throw failure
            }
        }

        return attempted
    }
}

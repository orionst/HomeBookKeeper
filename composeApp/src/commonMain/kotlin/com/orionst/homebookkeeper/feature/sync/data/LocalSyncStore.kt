package com.orionst.homebookkeeper.feature.sync.data

import com.orionst.homebookkeeper.core.database.LibraryDatabase
import com.orionst.homebookkeeper.core.database.sync.CursorRecord
import com.orionst.homebookkeeper.core.database.sync.DisputeRecord
import com.orionst.homebookkeeper.core.database.sync.PendingRecord
import com.orionst.homebookkeeper.core.database.sync.SnapshotRecord
import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.feature.books.data.local.toDomain
import com.orionst.homebookkeeper.feature.books.data.local.toRecord
import com.orionst.homebookkeeper.feature.sync.domain.BookVersion
import com.orionst.homebookkeeper.feature.sync.domain.Change
import com.orionst.homebookkeeper.feature.sync.domain.Conflict
import com.orionst.homebookkeeper.feature.sync.domain.Field
import com.orionst.homebookkeeper.feature.sync.domain.IncomingRevision
import com.orionst.homebookkeeper.feature.sync.domain.Merge
import com.orionst.homebookkeeper.feature.sync.domain.OutgoingChange
import com.orionst.homebookkeeper.feature.sync.domain.SyncPosition
import com.orionst.homebookkeeper.feature.sync.domain.SyncStore
import com.orionst.homebookkeeper.feature.sync.domain.mergeBooks
import kotlin.uuid.Uuid

internal class LocalSyncStore(private val database: LibraryDatabase) : SyncStore {
    private val books = database.books
    private val sync = database.sync

    override suspend fun position() = sync.cursor()?.let {
        SyncPosition(timestamp = it.timestamp, id = it.id)
    }

    // A download may have replaced the row while a user was typing in the editor.
    suspend fun saveDraft(draft: Change, original: Change?): Change = database.transaction {
        val id = draft.book.id
        val latest = books.book(id)?.toDomain()?.let {
            Change(it)
        }
        val previous = sync.snapshot(id)

        if (original == null || latest == original || previous == null) {
            edit(draft)
            draft
        } else {
            val incoming = latest ?: previous.body.decode(id)
            val merge = mergeBooks(original, draft, incoming)

            if (merge.conflicts.isNotEmpty()) {
                edit(draft)
                sync.save(
                    DisputeRecord(
                        id = id,
                        previous = original.fields().toString(),
                        local = draft.fields().toString(),
                        remote = incoming.fields().toString(),
                        version = previous.version,
                    )
                )
            } else {
                edit(merge.change)
            }

            merge.change
        }
    }

    override suspend fun receive(revision: IncomingRevision) {
        val next = SnapshotRecord(
            id = revision.change.book.id,
            revision = revision.version.number,
            version = revision.version.updateTime,
            body = revision.change.fields().toString(),
        )
        val operation = revision.operation
        val cursor =
            CursorRecord(timestamp = revision.position.timestamp, id = revision.position.id)

        database.transaction {
            val id = next.id
            val previous = sync.snapshot(id)
            val draft = sync.pending(id)
            val remote = next.body.decode(id)

            if (previous == null || previous.revision < next.revision) {
                val base = sync.conflict(id)?.previous ?: previous?.body
                val local = draft?.body?.decode(id)
                val merged = if (local == null || draft.operation == operation) {
                    Merge(remote)
                } else {
                    mergeBooks(base?.decode(id), local, remote)
                }

                sync.save(next)
                sync.clearConflict(id)

                when {
                    merged.conflicts.isNotEmpty() -> {
                        sync.save(
                            DisputeRecord(
                                id = id,
                                previous = base,
                                local = checkNotNull(draft).body,
                                remote = next.body,
                                version = next.version,
                            )
                        )
                    }
                    merged.change == remote -> {
                        sync.acknowledge(id)
                        apply(remote, synced = true)
                    }
                    else -> edit(merged.change)
                }
            }

            sync.save(cursor)
        }
    }

    override suspend fun outbox() = sync.readyToSend().map { entry ->
        val previous = sync.snapshot(entry.id)?.let {
            BookVersion(number = it.revision, updateTime = it.version)
        }
        OutgoingChange(
            change = entry.body.decode(entry.id),
            operation = entry.operation,
            previous = previous,
        )
    }

    override suspend fun isCurrent(entry: OutgoingChange) =
        sync.pending(entry.change.book.id)?.operation == entry.operation

    override suspend fun pendingCount() = sync.pendingCount()

    override suspend fun conflicts() = sync.conflicts().map {
        it.toConflict()
    }

    override suspend fun resolve(conflict: Conflict, preferRemote: Set<Field>) =
        database.transaction {
            val id = conflict.local.book.id
            if (sync.conflict(id)?.version != conflict.version) {
                throw LibraryFailure(Problem.Invalid)
            }

            val resolved =
                mergeBooks(conflict.base, conflict.local, conflict.remote, preferRemote).change
            sync.clearConflict(id)
            if (resolved == conflict.remote) {
                sync.acknowledge(id)
                apply(resolved, synced = true)
            } else {
                edit(resolved)
            }
        }

    private suspend fun edit(change: Change) {
        val id = change.book.id
        if (sync.conflict(id) != null) throw LibraryFailure(Problem.Invalid)

        apply(change, synced = false)
        sync.enqueue(
            PendingRecord(
                id = id,
                operation = Uuid.random().toString(),
                body = change.fields().toString(),
            )
        )
    }

    private suspend fun apply(change: Change, synced: Boolean) {
        if (change.deleted) books.delete(change.book.id)
        else books.save(change.book.toRecord(isSynced = synced))
    }

    private fun DisputeRecord.toConflict() =
        Conflict(previous?.decode(id), local.decode(id), remote.decode(id), version)
}

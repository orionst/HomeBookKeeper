package com.orionst.homebookkeeper.feature.sync.domain

data class SyncPosition(val timestamp: String, val id: String)

data class BookVersion(val number: Long, val updateTime: String)

data class IncomingRevision(
    val change: Change,
    val version: BookVersion,
    val operation: String,
    val position: SyncPosition,
)

data class OutgoingChange(
    val change: Change,
    val operation: String,
    val previous: BookVersion?,
)

interface RemoteBooks {
    suspend fun page(after: SyncPosition?, size: Int): List<IncomingRevision>

    suspend fun publish(entry: OutgoingChange)
}

interface SyncStore {
    suspend fun position(): SyncPosition?

    suspend fun receive(revision: IncomingRevision)

    suspend fun outbox(): List<OutgoingChange>

    suspend fun isCurrent(entry: OutgoingChange): Boolean

    suspend fun pendingCount(): Int

    suspend fun conflicts(): List<Conflict>

    suspend fun resolve(conflict: Conflict, preferRemote: Set<Field>)
}

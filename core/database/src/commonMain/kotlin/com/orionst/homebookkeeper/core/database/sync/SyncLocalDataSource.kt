package com.orionst.homebookkeeper.core.database.sync

interface SyncLocalDataSource {
    suspend fun enqueue(item: PendingRecord)

    suspend fun pending(id: String): PendingRecord?

    suspend fun readyToSend(): List<PendingRecord>

    suspend fun pendingCount(): Int

    suspend fun acknowledge(id: String)

    suspend fun save(snapshot: SnapshotRecord)

    suspend fun snapshot(id: String): SnapshotRecord?

    suspend fun save(conflict: DisputeRecord)

    suspend fun conflict(id: String): DisputeRecord?

    suspend fun conflicts(): List<DisputeRecord>

    suspend fun clearConflict(id: String)

    suspend fun save(cursor: CursorRecord)

    suspend fun cursor(): CursorRecord?
}

package com.orionst.homebookkeeper.core.database.sync

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
internal interface SyncDao {
    @Upsert
    suspend fun enqueue(item: PendingEntity)

    @Query("SELECT * FROM sync_queue WHERE id=:id")
    suspend fun pending(id: String): PendingEntity?

    @Query("SELECT * FROM sync_queue WHERE id NOT IN (SELECT id FROM sync_conflicts)")
    suspend fun readyToSend(): List<PendingEntity>

    @Query("SELECT COUNT(*) FROM sync_queue")
    suspend fun pendingCount(): Int

    @Query("DELETE FROM sync_queue WHERE id=:id")
    suspend fun acknowledge(id: String)

    @Upsert
    suspend fun save(snapshot: SnapshotEntity)

    @Query("SELECT * FROM sync_snapshots WHERE id=:id")
    suspend fun snapshot(id: String): SnapshotEntity?

    @Upsert
    suspend fun save(conflict: DisputeEntity)

    @Query("SELECT * FROM sync_conflicts WHERE id=:id")
    suspend fun conflict(id: String): DisputeEntity?

    @Query("SELECT * FROM sync_conflicts")
    suspend fun conflicts(): List<DisputeEntity>

    @Query("DELETE FROM sync_conflicts WHERE id=:id")
    suspend fun clearConflict(id: String)

    @Upsert
    suspend fun save(cursor: CursorEntity)

    @Query("SELECT * FROM sync_state LIMIT 1")
    suspend fun cursor(): CursorEntity?
}

package com.orionst.homebookkeeper.core.database.sync

internal class RoomSyncLocalDataSource(private val dao: SyncDao) : SyncLocalDataSource {
    override suspend fun enqueue(item: PendingRecord) =
        dao.enqueue(PendingEntity(id = item.id, operation = item.operation, body = item.body))

    override suspend fun pending(id: String) = dao.pending(id)?.toRecord()

    override suspend fun readyToSend() = dao.readyToSend().map {
        it.toRecord()
    }

    override suspend fun pendingCount() = dao.pendingCount()

    override suspend fun acknowledge(id: String) = dao.acknowledge(id)

    override suspend fun save(snapshot: SnapshotRecord) = dao.save(
        SnapshotEntity(
            id = snapshot.id,
            revision = snapshot.revision,
            version = snapshot.version,
            body = snapshot.body,
        )
    )

    override suspend fun snapshot(id: String) = dao.snapshot(id)?.let {
        SnapshotRecord(id = it.id, revision = it.revision, version = it.version, body = it.body)
    }

    override suspend fun save(conflict: DisputeRecord) = dao.save(
        DisputeEntity(
            id = conflict.id,
            previous = conflict.previous,
            local = conflict.local,
            remote = conflict.remote,
            version = conflict.version,
        )
    )

    override suspend fun conflict(id: String) = dao.conflict(id)?.toRecord()

    override suspend fun conflicts() = dao.conflicts().map {
        it.toRecord()
    }

    override suspend fun clearConflict(id: String) = dao.clearConflict(id)

    override suspend fun save(cursor: CursorRecord) =
        dao.save(CursorEntity(timestamp = cursor.timestamp, id = cursor.id))

    override suspend fun cursor() = dao.cursor()?.let {
        CursorRecord(timestamp = it.timestamp, id = it.id)
    }

    private fun PendingEntity.toRecord() =
        PendingRecord(id = id, operation = operation, body = body)

    private fun DisputeEntity.toRecord() = DisputeRecord(
        id = id,
        previous = previous,
        local = local,
        remote = remote,
        version = version,
    )
}

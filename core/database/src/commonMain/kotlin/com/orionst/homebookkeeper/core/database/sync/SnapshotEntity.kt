package com.orionst.homebookkeeper.core.database.sync

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_snapshots")
internal data class SnapshotEntity(
    @PrimaryKey val id: String,
    val revision: Long,
    val version: String,
    val body: String,
)

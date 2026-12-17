package com.orionst.homebookkeeper.core.database.sync

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_queue")
internal data class PendingEntity(
    @PrimaryKey val id: String,
    val operation: String,
    val body: String,
)

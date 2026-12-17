package com.orionst.homebookkeeper.core.database.sync

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_conflicts")
internal data class DisputeEntity(
    @PrimaryKey val id: String,
    val previous: String?,
    val local: String,
    val remote: String,
    val version: String,
)

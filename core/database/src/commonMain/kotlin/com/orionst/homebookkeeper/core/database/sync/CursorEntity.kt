package com.orionst.homebookkeeper.core.database.sync

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_state")
internal data class CursorEntity(
    val timestamp: String,
    val id: String,
    @PrimaryKey val stream: String = "books",
)

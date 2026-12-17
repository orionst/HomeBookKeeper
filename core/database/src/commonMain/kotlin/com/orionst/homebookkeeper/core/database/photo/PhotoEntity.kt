package com.orionst.homebookkeeper.core.database.photo

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photos")
internal data class PhotoEntity(
    @PrimaryKey val hash: String,
    val original: String?,
    val uploaded: Boolean,
)

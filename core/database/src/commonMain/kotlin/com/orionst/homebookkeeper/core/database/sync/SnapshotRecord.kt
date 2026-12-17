package com.orionst.homebookkeeper.core.database.sync

data class SnapshotRecord(
    val id: String,
    val revision: Long,
    val version: String,
    val body: String,
)

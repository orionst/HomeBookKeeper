package com.orionst.homebookkeeper.core.database.sync

data class DisputeRecord(
    val id: String,
    val previous: String?,
    val local: String,
    val remote: String,
    val version: String,
)

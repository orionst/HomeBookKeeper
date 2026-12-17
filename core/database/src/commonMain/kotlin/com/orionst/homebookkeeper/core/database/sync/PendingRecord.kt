package com.orionst.homebookkeeper.core.database.sync

data class PendingRecord(val id: String, val operation: String, val body: String)

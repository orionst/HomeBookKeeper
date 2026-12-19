package com.orionst.homebookkeeper.feature.sync.domain

import com.orionst.homebookkeeper.common.Problem

data class SyncState(
    val status: Status = Status.LocalOnly,
    val pending: Int = 0,
    val conflicts: List<Conflict> = emptyList(),
    val error: Problem? = null,
    val lastSuccess: Long? = null,
)

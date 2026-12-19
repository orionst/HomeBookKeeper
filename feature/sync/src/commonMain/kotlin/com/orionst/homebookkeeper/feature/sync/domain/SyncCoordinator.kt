package com.orionst.homebookkeeper.feature.sync.domain

import kotlinx.coroutines.flow.StateFlow

interface SyncCoordinator {
    val state: StateFlow<SyncState>

    suspend fun synchronize()

    suspend fun resolve(conflict: Conflict, preferRemote: Set<Field>)
}

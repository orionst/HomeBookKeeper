package com.orionst.homebookkeeper.feature.sync.presentation

import com.orionst.homebookkeeper.core.presentation.ActionModel
import com.orionst.homebookkeeper.feature.sync.domain.Conflict
import com.orionst.homebookkeeper.feature.sync.domain.Field
import com.orionst.homebookkeeper.feature.sync.domain.SyncCoordinator

class SyncViewModel(
    private val sync: SyncCoordinator,
    private val requestSync: () -> Unit,
) : ActionModel() {
    val state = sync.state

    fun syncNow() = requestSync()

    fun resolve(item: Conflict, selected: Set<Field>) = launchAction {
        sync.resolve(item, selected)
    }
}

package com.orionst.homebookkeeper.workspace

import com.orionst.homebookkeeper.feature.auth.domain.AccountSession
import com.orionst.homebookkeeper.feature.family.domain.FamilySession
import kotlinx.coroutines.flow.StateFlow

interface Workspace : AccountSession, FamilySession {
    val library: StateFlow<Library?>

    fun syncNow()
}

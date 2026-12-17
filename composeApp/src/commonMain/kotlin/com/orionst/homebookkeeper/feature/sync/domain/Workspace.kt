package com.orionst.homebookkeeper.feature.sync.domain

import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.feature.auth.domain.AccountSession
import com.orionst.homebookkeeper.feature.family.domain.FamilySession
import kotlinx.coroutines.flow.StateFlow

interface Workspace : AccountSession, FamilySession {
    val library: StateFlow<Library?>

    fun syncNow()
}

internal interface LibraryLifecycle {
    val library: StateFlow<Library?>
    val startupError: StateFlow<Problem?>

    suspend fun initialize()

    suspend fun runForeground()
}

package com.orionst.homebookkeeper.workspace

import com.orionst.homebookkeeper.common.Problem
import kotlinx.coroutines.flow.StateFlow

internal interface LibraryLifecycle {
    val library: StateFlow<Library?>
    val startupError: StateFlow<Problem?>

    suspend fun initialize()

    suspend fun runForeground()
}

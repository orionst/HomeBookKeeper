package com.orionst.homebookkeeper.feature.sync.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orionst.homebookkeeper.feature.sync.domain.LibraryLifecycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class LibraryViewModel(private val workspace: LibraryLifecycle) : ViewModel() {
    val library = workspace.library
    val startupError = workspace.startupError
    private var foreground: Job? = null

    init {
        viewModelScope.launch {
            workspace.initialize()
        }
    }

    fun onStart() {
        if (foreground?.isActive != true) {
            foreground = viewModelScope.launch {
                workspace.runForeground()
            }
        }
    }

    fun onStop() {
        foreground?.cancel()
        foreground = null
    }
}

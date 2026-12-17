package com.orionst.homebookkeeper.core.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ActionState(
    val busy: Boolean = false,
    val error: Problem? = null,
    val sent: Boolean = false,
)

abstract class ActionModel : ViewModel() {
    private val current = MutableStateFlow(ActionState())
    val action = current.asStateFlow()

    protected fun launchAction(sent: Boolean = false, action: suspend () -> Unit) {
        if (!current.value.busy) {
            current.value = ActionState(busy = true)
            viewModelScope.launch {
                current.value = try {
                    action()
                    ActionState(sent = sent)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: LibraryFailure) {
                    ActionState(error = failure.problem)
                } catch (_: Exception) {
                    ActionState(error = Problem.Other)
                }
            }
        }
    }
}

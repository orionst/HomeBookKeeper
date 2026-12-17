package com.orionst.homebookkeeper.feature.sync.domain

import com.orionst.homebookkeeper.core.domain.Problem
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withTimeoutOrNull

internal class SyncLoop {
    private val wake = Channel<Unit>(Channel.CONFLATED)

    fun request() {
        wake.trySend(Unit)
    }

    suspend fun runForeground(runOnce: suspend () -> Problem?) {
        var retryDelay = 2_000L
        while (currentCoroutineContext().isActive) {
            val failure = runOnce()
            val delay = when (failure) {
                null -> {
                    retryDelay = 2_000L
                    30_000L
                }
                Problem.Limit -> 900_000L
                else ->
                    retryDelay.also {
                        retryDelay = (retryDelay * 2).coerceAtMost(300_000)
                    }
            }
            withTimeoutOrNull(delay) {
                wake.receive()
            }
        }
    }
}

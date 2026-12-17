package com.orionst.homebookkeeper.di

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.orionst.homebookkeeper.BookApplication
import com.orionst.homebookkeeper.core.domain.Problem
import java.util.concurrent.TimeUnit

internal class AndroidSyncScheduler(private val context: Context) {
    private val connected =
        Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    fun scheduleBackground() {
        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "upload",
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                OneTimeWorkRequestBuilder<LibraryWorker>().setConstraints(connected).build(),
            )
    }

    fun schedulePolling() {
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "library",
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<LibraryWorker>(15, TimeUnit.MINUTES)
                    .setConstraints(connected)
                    .build(),
            )
    }
}

class LibraryWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val graph = (applicationContext as BookApplication).container.graph
        return when (graph.runOnce()) {
            Problem.Offline,
            Problem.Limit,
            Problem.Other -> {
                Result.retry()
            }
            else -> Result.success()
        }
    }
}

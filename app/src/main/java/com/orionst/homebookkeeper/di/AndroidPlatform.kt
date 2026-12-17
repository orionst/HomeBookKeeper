package com.orionst.homebookkeeper.di

import android.content.Context
import com.orionst.homebookkeeper.core.database.openLibraryDatabase
import com.orionst.homebookkeeper.feature.auth.data.AndroidSessionVault
import com.orionst.homebookkeeper.feature.auth.data.SessionVault
import com.orionst.homebookkeeper.feature.photos.data.AndroidPhotoFiles
import com.orionst.homebookkeeper.feature.photos.data.PhotoFiles

class AndroidPlatform(private val context: Context) : LibraryPlatform {
    override val vault: SessionVault = AndroidSessionVault(context)
    override val photos: PhotoFiles = AndroidPhotoFiles(context)

    override fun database(name: String) = openLibraryDatabase(context, name)

    private val scheduler = AndroidSyncScheduler(context)

    override fun scheduleBackground() = scheduler.scheduleBackground()

    fun schedulePolling() = scheduler.schedulePolling()
}

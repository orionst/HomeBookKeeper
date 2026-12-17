package com.orionst.homebookkeeper

import com.orionst.homebookkeeper.core.database.openLibraryDatabase
import com.orionst.homebookkeeper.di.LibraryPlatform
import com.orionst.homebookkeeper.feature.auth.data.DesktopSessionVault
import com.orionst.homebookkeeper.feature.auth.data.SessionVault
import com.orionst.homebookkeeper.feature.photos.data.DesktopPhotoFiles
import com.orionst.homebookkeeper.feature.photos.data.PhotoFiles
import java.io.File

internal class DesktopPlatform(private val root: File) : LibraryPlatform {
    override val vault: SessionVault = DesktopSessionVault(root)
    override val photos: PhotoFiles = DesktopPhotoFiles(root)

    override fun database(name: String) = openLibraryDatabase(File(root, name))
}

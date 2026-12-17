package com.orionst.homebookkeeper.feature.auth.data

import com.github.javakeyring.Keyring
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class DesktopSessionVault(private val root: File) : SessionVault {
    private val marker = File(root, "signed-in")

    override suspend fun read(): String? = withContext(Dispatchers.IO) {
        if (!marker.exists()) {
            null
        } else {
            Keyring.create().use {
                it.getPassword("HomeBookKeeper", "Firebase")
            }
        }
    }

    override suspend fun write(value: String?): Unit = withContext(Dispatchers.IO) {
        Keyring.create().use { keyring ->
            if (value == null) {
                keyring.deletePassword("HomeBookKeeper", "Firebase")
                marker.delete()
            } else {
                keyring.setPassword("HomeBookKeeper", "Firebase", value)
                marker.createNewFile()
            }
        }
    }
}

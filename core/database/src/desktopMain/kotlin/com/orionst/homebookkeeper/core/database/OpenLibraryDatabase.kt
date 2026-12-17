package com.orionst.homebookkeeper.core.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.io.File

fun openLibraryDatabase(file: File): LibraryDatabase = RoomLibraryDatabase(
    Room.databaseBuilder<AppDatabase>(file.absolutePath)
        .setDriver(BundledSQLiteDriver())
        .build()
)

package com.orionst.homebookkeeper.core.database

import android.content.Context
import androidx.room.Room

fun openLibraryDatabase(context: Context, name: String): LibraryDatabase =
    RoomLibraryDatabase(Room.databaseBuilder<AppDatabase>(context, name).build())

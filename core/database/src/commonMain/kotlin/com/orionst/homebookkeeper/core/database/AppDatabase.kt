package com.orionst.homebookkeeper.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import com.orionst.homebookkeeper.core.database.book.BookDao
import com.orionst.homebookkeeper.core.database.book.BookEntity
import com.orionst.homebookkeeper.core.database.family.FamilyDao
import com.orionst.homebookkeeper.core.database.family.FamilyEntity
import com.orionst.homebookkeeper.core.database.family.MemberEntity
import com.orionst.homebookkeeper.core.database.photo.PhotoDao
import com.orionst.homebookkeeper.core.database.photo.PhotoEntity
import com.orionst.homebookkeeper.core.database.sync.CursorEntity
import com.orionst.homebookkeeper.core.database.sync.DisputeEntity
import com.orionst.homebookkeeper.core.database.sync.PendingEntity
import com.orionst.homebookkeeper.core.database.sync.SnapshotEntity
import com.orionst.homebookkeeper.core.database.sync.SyncDao

@ConstructedBy(AppDatabaseConstructor::class)
@Database(
    entities = [
        BookEntity::class,
        PendingEntity::class,
        SnapshotEntity::class,
        DisputeEntity::class,
        CursorEntity::class,
        PhotoEntity::class,
        FamilyEntity::class,
        MemberEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao

    abstract fun photoDao(): PhotoDao

    abstract fun familyDao(): FamilyDao

    abstract fun syncDao(): SyncDao
}

internal expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

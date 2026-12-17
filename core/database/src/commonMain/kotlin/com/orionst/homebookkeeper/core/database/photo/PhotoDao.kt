package com.orionst.homebookkeeper.core.database.photo

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
internal interface PhotoDao {
    @Upsert
    suspend fun save(photo: PhotoEntity)

    @Query("SELECT * FROM photos WHERE hash=:id")
    suspend fun photo(id: String): PhotoEntity?
}

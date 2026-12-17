package com.orionst.homebookkeeper.core.database.family

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "families")
internal data class FamilyEntity(@PrimaryKey val id: String, val name: String, val owner: String)

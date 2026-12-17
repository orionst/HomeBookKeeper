package com.orionst.homebookkeeper.core.database.family

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
internal data class MemberEntity(@PrimaryKey val uid: String, val email: String)

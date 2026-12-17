package com.orionst.homebookkeeper.core.database.family

interface FamilyLocalDataSource {
    suspend fun rememberFamily(family: FamilyRecord)

    suspend fun cachedFamily(): FamilyRecord?
}

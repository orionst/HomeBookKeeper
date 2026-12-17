package com.orionst.homebookkeeper.core.database.family

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

@Dao
internal abstract class FamilyDao : FamilyLocalDataSource {
    @Upsert
    abstract suspend fun save(family: FamilyEntity)

    @Upsert
    abstract suspend fun save(members: List<MemberEntity>)

    @Query("DELETE FROM members")
    abstract suspend fun clearMembers()

    @Query("SELECT * FROM members")
    abstract suspend fun members(): List<MemberEntity>

    @Query("SELECT * FROM families LIMIT 1")
    abstract suspend fun family(): FamilyEntity?

    @Transaction
    override suspend fun rememberFamily(family: FamilyRecord) {
        save(FamilyEntity(family.id, family.name, family.owner))
        clearMembers()
        save(
            family.members.map {
                MemberEntity(it.uid, it.email)
            }
        )
    }

    @Transaction
    override suspend fun cachedFamily(): FamilyRecord? {
        return family()?.let { family ->
            FamilyRecord(
                family.id,
                family.name,
                family.owner,
                members().map {
                    MemberRecord(it.uid, it.email)
                },
            )
        }
    }
}

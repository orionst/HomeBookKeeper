package com.orionst.homebookkeeper.core.database.family

data class FamilyRecord(
    val id: String,
    val name: String,
    val owner: String,
    val members: List<MemberRecord>,
)

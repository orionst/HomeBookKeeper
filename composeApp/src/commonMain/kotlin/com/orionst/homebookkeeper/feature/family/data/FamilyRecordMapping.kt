package com.orionst.homebookkeeper.feature.family.data

import com.orionst.homebookkeeper.core.database.family.FamilyRecord
import com.orionst.homebookkeeper.core.database.family.MemberRecord
import com.orionst.homebookkeeper.feature.family.domain.Family
import com.orionst.homebookkeeper.feature.family.domain.Member

internal fun FamilyRecord.toDomain() = Family(
    id = id,
    name = name,
    owner = owner,
    members = members.map {
        Member(uid = it.uid, email = it.email)
    },
)

internal fun Family.toRecord() = FamilyRecord(
    id = id,
    name = name,
    owner = owner,
    members = members.map {
        MemberRecord(uid = it.uid, email = it.email)
    },
)

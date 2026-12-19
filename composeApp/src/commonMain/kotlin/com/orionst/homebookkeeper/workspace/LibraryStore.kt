package com.orionst.homebookkeeper.workspace

import com.orionst.homebookkeeper.api.auth.Account
import com.orionst.homebookkeeper.feature.family.domain.Family

internal interface LibraryStore {
    fun keyFor(user: Account?): String

    fun open(user: Account?): Library

    suspend fun cachedFamily(key: String): Family?

    suspend fun rememberFamily(key: String, family: Family)
}

package com.orionst.homebookkeeper.feature.auth.domain

import com.orionst.homebookkeeper.api.auth.Account
import kotlinx.coroutines.flow.StateFlow

interface SessionRepository {
    val account: StateFlow<Account?>

    suspend fun signIn(email: String, password: String, register: Boolean)

    suspend fun verify()

    suspend fun reset(email: String)

    suspend fun signOut()

    suspend fun restore()

    suspend fun updateMembership(uid: String, family: String?)
}

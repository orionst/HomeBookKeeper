package com.orionst.homebookkeeper.feature.auth.domain

import kotlinx.coroutines.flow.StateFlow

data class Account(
    val uid: String,
    val email: String,
    val verified: Boolean,
    val family: String? = null,
)

interface AccountSession {
    val account: StateFlow<Account?>

    suspend fun signIn(email: String, password: String, register: Boolean)

    suspend fun verify()

    suspend fun reset(email: String)

    suspend fun logout()
}

internal interface SessionRepository {
    val account: StateFlow<Account?>

    suspend fun signIn(email: String, password: String, register: Boolean)

    suspend fun verify()

    suspend fun reset(email: String)

    suspend fun signOut()

    suspend fun restore()

    suspend fun updateMembership(uid: String, family: String?)
}

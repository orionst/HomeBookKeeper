package com.orionst.homebookkeeper.feature.family.domain

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import kotlinx.coroutines.flow.StateFlow

data class Invitation(val id: String, val name: String, val family: String)

data class Member(val uid: String, val email: String)

data class Family(val id: String, val name: String, val owner: String, val members: List<Member>) {
    fun isOwner(uid: String) = owner == uid

    fun invitationAddress(senderId: String, email: String): String {
        if (!isOwner(senderId)) throw LibraryFailure(Problem.Access)
        val address = email.trim().lowercase()
        if (
            '@' !in address ||
                members.any {
                    it.email.equals(address, ignoreCase = true)
                }
        ) {
            throw LibraryFailure(Problem.Invalid)
        }
        return address
    }
}

internal fun validatedFamilyName(name: String): String {
    if (name.isBlank() || name.length > 100) throw LibraryFailure(Problem.Invalid)
    return name.trim()
}

interface FamilySession {
    val family: StateFlow<Family?>
    val invitations: StateFlow<List<Invitation>>

    suspend fun createFamily(name: String)

    suspend fun inviteMember(email: String)

    suspend fun respondTo(invitation: Invitation, accept: Boolean)

    suspend fun removeMember(uid: String)

    suspend fun refresh()
}

internal interface FamilyRepository {
    suspend fun create(name: String)

    suspend fun invite(email: String)

    suspend fun respond(invitation: Invitation, accept: Boolean)

    suspend fun remove(uid: String)

    suspend fun invitations(): List<Invitation>

    suspend fun family(): Family?
}

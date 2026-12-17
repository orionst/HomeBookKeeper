package com.orionst.homebookkeeper.feature.family.data

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.core.network.Firestore
import com.orionst.homebookkeeper.core.network.json
import com.orionst.homebookkeeper.core.network.string
import com.orionst.homebookkeeper.feature.auth.domain.Account
import com.orionst.homebookkeeper.feature.family.domain.Family
import com.orionst.homebookkeeper.feature.family.domain.FamilyRepository
import com.orionst.homebookkeeper.feature.family.domain.Invitation
import com.orionst.homebookkeeper.feature.family.domain.Member
import com.orionst.homebookkeeper.feature.family.domain.validatedFamilyName
import kotlin.uuid.Uuid
import okio.ByteString.Companion.encodeUtf8

internal class FamilyStore(private val db: Firestore, private val user: Account) :
    FamilyRepository {
    private val profile = "users/${user.uid}"

    suspend fun membership() = db.get(profile)?.value("family")

    private fun join(id: String, invitation: String) = arrayOf(
        db.write(profile, json("family" to string(id))),
        db.write(
            "families/$id/members/${user.uid}",
            json(
                "email" to string(user.email),
                "invitation" to string(invitation),
            ),
        ),
    )

    override suspend fun create(name: String) {
        val familyName = validatedFamilyName(name)
        val id = Uuid.random().toString()

        db.commit(
            db.write(
                "families/$id",
                json("owner" to string(user.uid), "name" to string(familyName)),
            ),
            *join(id = id, invitation = ""),
        )
    }

    override suspend fun invite(email: String) {
        val family = family() ?: throw LibraryFailure(Problem.Access)
        val address = family.invitationAddress(senderId = user.uid, email = email)

        // Create-only writes prevent duplicate invitations from surviving a later removal.
        val invitationId = "${family.id}:$address".encodeUtf8().sha256().hex()

        db.commit(
            db.write(
                "invitations/$invitationId",
                json(
                    "family" to string(family.id),
                    "name" to string(family.name),
                    "email" to string(address),
                ),
            )
        )
    }

    override suspend fun respond(invitation: Invitation, accept: Boolean) {
        val remove = db.delete("invitations/${invitation.id}")
        if (accept) {
            db.commit(*join(id = invitation.family, invitation = invitation.id), remove)
        } else {
            db.commit(remove)
        }
    }

    override suspend fun remove(uid: String) {
        val id = membership() ?: throw LibraryFailure(Problem.Access)
        db.commit(db.delete("families/$id/members/$uid"), db.delete("users/$uid"))
    }

    override suspend fun invitations() = db.query(path = "invitations", email = user.email).map {
        Invitation(id = it.id, name = it.value("name"), family = it.value("family"))
    }

    override suspend fun family(): Family? {
        return membership()?.let { id ->
            val info = db.get("families/$id") ?: throw LibraryFailure(Problem.Access)
            val members = db.query("families/$id/members").map {
                Member(it.id, it.value("email"))
            }

            Family(
                id = id,
                name = info.value("name"),
                owner = info.value("owner"),
                members = members,
            )
        }
    }
}

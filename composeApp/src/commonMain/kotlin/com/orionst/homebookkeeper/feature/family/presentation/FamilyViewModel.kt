package com.orionst.homebookkeeper.feature.family.presentation

import com.orionst.homebookkeeper.core.presentation.ActionModel
import com.orionst.homebookkeeper.feature.family.domain.FamilySession
import com.orionst.homebookkeeper.feature.family.domain.Invitation
import com.orionst.homebookkeeper.feature.family.domain.Member

class FamilyViewModel(private val session: FamilySession) : ActionModel() {
    val family = session.family
    val invitations = session.invitations

    fun refresh() = launchAction {
        session.refresh()
    }

    fun createFamily(name: String) = launchAction {
        session.createFamily(name)
    }

    fun inviteMember(email: String) = launchAction(sent = true) {
        session.inviteMember(email)
    }

    fun removeMember(member: Member) = launchAction {
        session.removeMember(member.uid)
    }

    fun respondTo(item: Invitation, accept: Boolean) = launchAction {
        session.respondTo(invitation = item, accept = accept)
    }
}

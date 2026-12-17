package com.orionst.homebookkeeper.feature.auth.presentation

import com.orionst.homebookkeeper.core.presentation.ActionModel
import com.orionst.homebookkeeper.feature.auth.domain.AccountSession

class AuthViewModel(private val session: AccountSession) : ActionModel() {
    val account = session.account

    fun login(email: String, password: String, register: Boolean) = launchAction {
        session.signIn(email, password, register)
    }

    fun reset(email: String) = launchAction(sent = true) {
        session.reset(email)
    }

    fun verify() = launchAction {
        session.verify()
    }

    fun logout() = launchAction {
        session.logout()
    }
}

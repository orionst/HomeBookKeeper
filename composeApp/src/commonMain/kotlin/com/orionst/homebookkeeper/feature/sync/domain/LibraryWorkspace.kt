package com.orionst.homebookkeeper.feature.sync.domain

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.feature.auth.domain.Account
import com.orionst.homebookkeeper.feature.auth.domain.SessionRepository
import com.orionst.homebookkeeper.feature.family.domain.Family
import com.orionst.homebookkeeper.feature.family.domain.FamilyRepository
import com.orionst.homebookkeeper.feature.family.domain.Invitation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal interface LibraryStore {
    fun keyFor(user: Account?): String

    fun open(user: Account?): Library

    suspend fun cachedFamily(key: String): Family?

    suspend fun rememberFamily(key: String, family: Family)
}

internal class LibraryWorkspace(
    private val sessions: SessionRepository,
    private val libraries: LibraryStore,
    private val familyRepository: (Account) -> FamilyRepository,
    private val loop: SyncLoop,
) : Workspace, LibraryLifecycle {
    override val account = sessions.account
    private val gate = Mutex()
    private var initialized = false

    private val startupFailure = MutableStateFlow<Problem?>(null)
    override val startupError = startupFailure.asStateFlow()

    private val active = MutableStateFlow<Library?>(null)
    override val library = active.asStateFlow()

    private val group = MutableStateFlow<Family?>(null)
    override val family = group.asStateFlow()

    private val inbox = MutableStateFlow<List<Invitation>>(emptyList())
    override val invitations = inbox.asStateFlow()

    override suspend fun signIn(email: String, password: String, register: Boolean) {
        sessions.signIn(email = email, password = password, register = register)
        refresh()
    }

    override suspend fun verify() {
        sessions.verify()
        refresh()
    }

    override suspend fun reset(email: String) = sessions.reset(email)

    override suspend fun createFamily(name: String) = changeFamily {
        create(name)
    }

    override suspend fun respondTo(invitation: Invitation, accept: Boolean) = changeFamily {
        respond(invitation = invitation, accept = accept)
    }

    override suspend fun removeMember(uid: String) = changeFamily {
        remove(uid)
    }

    override suspend fun inviteMember(email: String) = families().invite(email)

    private suspend fun changeFamily(operation: suspend FamilyRepository.() -> Unit) {
        families().operation()
        refresh()
    }

    private fun families(): FamilyRepository {
        val user = sessions.account.value ?: throw LibraryFailure(Problem.Session)
        return familyRepository(user)
    }

    override suspend fun initialize() = gate.withLock {
        if (!initialized) {
            try {
                sessions.restore()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                startupFailure.value = Problem.Storage
            }

            open(sessions.account.value)
            initialized = true
        }
    }

    private suspend fun open(user: Account?) {
        val key = libraries.keyFor(user)
        if (active.value?.key != key) {
            val library = libraries.open(user)
            group.value = if (user?.family == null) null else libraries.cachedFamily(key)
            inbox.value = emptyList()
            active.value = library
        }
    }

    override suspend fun refresh() = gate.withLock {
        val user = sessions.account.value
        if (user != null && user.verified) {
            val store = families()
            val info = store.family()

            sessions.updateMembership(uid = user.uid, family = info?.id)

            open(sessions.account.value)
            group.value = info

            if (info == null) {
                inbox.value = store.invitations()
            } else {
                libraries.rememberFamily(checkNotNull(active.value).key, info)
                inbox.value = emptyList()
                syncNow()
            }
        }
    }

    override suspend fun logout() = gate.withLock {
        sessions.signOut()
        inbox.value = emptyList()
        open(null)
    }

    override fun syncNow() = loop.request()

    override suspend fun runForeground() = loop.runForeground(::runOnce)

    suspend fun runOnce(): Problem? {
        initialize()
        val account = sessions.account.value

        return if (account != null && account.verified) {
            try {
                if (account.family == null || group.value == null) refresh()
                active.value?.sync?.let { sync ->
                    sync.synchronize()
                    val problem = sync.state.value.error
                    if (problem == Problem.Access) refresh()
                    problem
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: LibraryFailure) {
                failure.problem
            } catch (_: Exception) {
                Problem.Other
            }
        } else {
            null
        }
    }
}

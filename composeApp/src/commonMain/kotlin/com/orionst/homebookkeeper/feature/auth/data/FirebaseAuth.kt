package com.orionst.homebookkeeper.feature.auth.data

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.core.network.FirebaseHttp
import com.orionst.homebookkeeper.core.network.json
import com.orionst.homebookkeeper.core.network.text
import com.orionst.homebookkeeper.feature.auth.domain.Account
import com.orionst.homebookkeeper.feature.auth.domain.SessionRepository
import io.ktor.http.parametersOf
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

interface SessionVault {
    suspend fun read(): String?

    suspend fun write(value: String?)
}

internal class FirebaseAuth(
    private val http: FirebaseHttp,
    private val vault: SessionVault,
) : SessionRepository {
    private val lock = Mutex()
    private val current = MutableStateFlow<Account?>(null)
    override val account = current.asStateFlow()
    private var refresh = ""
    private var idToken = ""
    private var expires = 0L

    override suspend fun restore() = lock.withLock {
        val data = vault.read()?.let {
            Json.parseToJsonElement(it).jsonObject
        }

        if (data != null) {
            refresh = data.text("refresh")
            current.value = Account(
                data.text("uid"),
                data.text("email"),
                data.text("verified").toBoolean(),
                data["family"]?.jsonPrimitive?.contentOrNull,
            )
        }
    }

    private suspend fun persist(user: Account) {
        vault.write(
            json(
                    "uid" to user.uid,
                    "email" to user.email,
                    "verified" to user.verified,
                    "refresh" to refresh,
                    "family" to user.family,
                )
                .toString()
        )
        current.value = user
    }

    override suspend fun updateMembership(uid: String, family: String?) = lock.withLock {
        val user = current.value
        if (user != null && uid == user.uid && family != user.family) {
            persist(user.copy(family = family))
        }
    }

    private suspend fun auth(action: String, body: JsonObject) = http
        .request("${http.config.authHost}/v1/accounts:$action?key=${http.config.apiKey}", body)
        .jsonObject

    override suspend fun signIn(email: String, password: String, register: Boolean) =
        lock.withLock {
            val action = if (register) "signUp" else "signInWithPassword"
            val result = auth(
                action,
                json(
                    "email" to email.trim(),
                    "password" to password,
                    "returnSecureToken" to true,
                ),
            )

            val token = result.text("idToken")
            val user = lookup(token)

            refresh = result.text("refreshToken")
            idToken = token
            expires = now() + 3300
            persist(user)

            if (!user.verified) sendVerification()
        }

    private suspend fun lookup(token: String): Account {
        val user =
            auth("lookup", json("idToken" to token)).getValue("users").jsonArray.first().jsonObject

        return Account(
            user.text("localId"),
            user.text("email"),
            user["emailVerified"]?.jsonPrimitive?.boolean == true,
        )
    }

    private suspend fun sendVerification() {
        auth("sendOobCode", json("requestType" to "VERIFY_EMAIL", "idToken" to idToken))
    }

    override suspend fun reset(email: String) {
        auth("sendOobCode", json("requestType" to "PASSWORD_RESET", "email" to email.trim()))
    }

    override suspend fun verify() = lock.withLock {
        refreshToken()
        val user = lookup(idToken)
        if (!user.verified) {
            sendVerification()
            throw LibraryFailure(Problem.Unverified)
        }
        persist(user)
    }

    private fun now() = Clock.System.now().epochSeconds

    private suspend fun refreshToken() {
        val response = http
            .request(
                "${http.config.tokenHost}/v1/token?key=${http.config.apiKey}",
                form = parametersOf(
                    "grant_type" to listOf("refresh_token"),
                    "refresh_token" to listOf(refresh),
                ),
            )
            .jsonObject

        refresh = response.text("refresh_token")
        idToken = response.text("id_token")
        expires = now() + 3300
        persist(checkNotNull(current.value))
    }

    suspend fun token(uid: String): String = lock.withLock {
        if (current.value?.uid != uid) throw LibraryFailure(Problem.Session)
        if (now() >= expires) refreshToken()
        idToken
    }

    override suspend fun signOut() = lock.withLock {
        vault.write(null)
        current.value = null
        idToken = ""
        refresh = ""
        expires = 0
    }
}

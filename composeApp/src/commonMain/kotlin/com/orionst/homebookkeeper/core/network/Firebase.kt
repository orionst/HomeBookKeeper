package com.orionst.homebookkeeper.core.network

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import io.ktor.client.HttpClient
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.Parameters
import io.ktor.http.contentType
import io.ktor.http.formUrlEncode
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

internal data class FirebaseConfig(
    val project: String = "homelibrary-debug",
    val apiKey: String = FIREBASE_API_KEY,
    val authHost: String = "https://identitytoolkit.googleapis.com",
    val tokenHost: String = "https://securetoken.googleapis.com",
    val databaseHost: String = "https://firestore.googleapis.com",
)

internal fun json(vararg fields: Pair<String, Any?>) = buildJsonObject {
    for ((key, value) in fields) {
        put(
            key,
            when (value) {
                null -> JsonNull
                is JsonElement -> value
                is Boolean -> JsonPrimitive(value)
                is Number -> JsonPrimitive(value)
                is String -> JsonPrimitive(value)
                else -> error("Unsupported JSON value for $key")
            },
        )
    }
}

internal fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content

internal class FirebaseHttp(val config: FirebaseConfig, private val client: HttpClient) {
    suspend fun request(
        url: String,
        body: JsonObject? = null,
        token: String? = null,
        form: Parameters? = null,
        allowMissing: Boolean = false,
    ): JsonElement {
        val response = try {
            client.request(url) {
                if (token != null) bearerAuth(token)
                if (body != null || form != null) {
                    method = HttpMethod.Post
                    contentType(
                        if (form == null) {
                            ContentType.Application.Json
                        } else {
                            ContentType.Application.FormUrlEncoded
                        }
                    )
                    setBody(form?.formUrlEncode() ?: body.toString())
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            throw LibraryFailure(Problem.Offline, error)
        }

        val code = response.status.value
        val missing = allowMissing && code == 404
        val result = if (missing) "" else response.bodyAsText()

        return when {
            missing -> JsonNull
            code in 200..299 -> Json.parseToJsonElement(result)
            else -> {
                throw LibraryFailure(
                    when {
                        code == 429 || "TOO_MANY_ATTEMPTS" in result -> Problem.Limit
                        code >= 500 -> Problem.Offline
                        code == 403 -> Problem.Access
                        code == 401 ||
                            "INVALID_REFRESH_TOKEN" in result ||
                            "TOKEN_EXPIRED" in result -> Problem.Session
                        code == 409 ||
                            "FAILED_PRECONDITION" in result ||
                            "ABORTED" in result -> Problem.Invalid
                        token == null -> Problem.Credentials
                        else -> Problem.Other
                    }
                )
            }
        }
    }
}

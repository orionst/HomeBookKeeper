package com.orionst.homebookkeeper.core.network

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

internal fun string(value: String) = json("stringValue" to value)

internal fun integer(value: Long) = json("integerValue" to value.toString())

internal fun JsonObject.field(key: String) =
    getValue(key).jsonObject.values.first().jsonPrimitive.content

internal data class Document(val name: String, val fields: JsonObject, val version: String) {
    val id
        get() = name.substringAfterLast('/')

    fun value(key: String) = fields.field(key)
}

private fun JsonElement.document(): Document {
    val record = jsonObject

    return Document(
        record.text("name"),
        record.getValue("fields").jsonObject,
        record.text("updateTime"),
    )
}

internal class Firestore(
    private val http: FirebaseHttp,
    val uid: String,
    private val token: suspend () -> String,
) {
    private val root = "projects/${http.config.project}/databases/(default)/documents"
    private val endpoint = "${http.config.databaseHost}/v1/$root"

    suspend fun get(path: String): Document? {
        val result = http.request("$endpoint/$path", token = token(), allowMissing = true)
        return if (result == JsonNull) null else result.document()
    }

    fun write(
        path: String,
        fields: JsonObject,
        version: String? = null,
        vararg timestamps: String,
    ) = buildJsonObject {
        put("update", json("name" to "$root/$path", "fields" to fields))
        put(
            "currentDocument",
            if (version == null) json("exists" to false) else json("updateTime" to version),
        )

        if (timestamps.isNotEmpty()) {
            put(
                "updateTransforms",
                JsonArray(
                    timestamps.map {
                        json("fieldPath" to it, "setToServerValue" to "REQUEST_TIME")
                    }
                ),
            )
        }
    }

    fun delete(path: String) =
        json("delete" to "$root/$path", "currentDocument" to json("exists" to true))

    suspend fun commit(vararg writes: JsonObject): String {
        val response = http.request(
            url = "$endpoint:commit",
            body = json("writes" to JsonArray(writes.toList())),
            token = token(),
        )
        return response.jsonObject.text("commitTime")
    }

    suspend fun query(
        path: String,
        email: String? = null,
        after: Pair<String, String>? = null,
        pageSize: Int? = null,
    ): List<Document> {
        val parent = path.substringBeforeLast('/', "")
        val url = if (parent.isEmpty()) endpoint else "$endpoint/$parent"
        val query = buildJsonObject {
            put("from", JsonArray(listOf(json("collectionId" to path.substringAfterLast('/')))))

            if (email != null) {
                put(
                    "where",
                    json(
                        "fieldFilter" to
                            json(
                                "field" to json("fieldPath" to "email"),
                                "op" to "EQUAL",
                                "value" to string(email),
                            )
                    ),
                )
            }

            if (pageSize != null) {
                put("limit", pageSize)
                put(
                    "orderBy",
                    JsonArray(
                        listOf("updatedAt", "__name__").map {
                            json("field" to json("fieldPath" to it), "direction" to "ASCENDING")
                        }
                    ),
                )
            }

            if (after != null) {
                put(
                    "startAt",
                    json(
                        "before" to false,
                        "values" to
                            JsonArray(
                                listOf(
                                    json("timestampValue" to after.first),
                                    json("referenceValue" to "$root/$path/${after.second}"),
                                )
                            ),
                    ),
                )
            }
        }

        return http
            .request(
                url = "$url:runQuery",
                body = json("structuredQuery" to query),
                token = token(),
            )
            .jsonArray
            .mapNotNull {
                it.jsonObject["document"]?.document()
            }
    }
}

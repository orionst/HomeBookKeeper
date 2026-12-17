package com.orionst.homebookkeeper.feature.sync.data

import com.orionst.homebookkeeper.core.network.field
import com.orionst.homebookkeeper.core.network.integer
import com.orionst.homebookkeeper.core.network.json
import com.orionst.homebookkeeper.core.network.string
import com.orionst.homebookkeeper.core.network.text
import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.photos.domain.photoIdPattern
import com.orionst.homebookkeeper.feature.sync.domain.Change
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

internal fun String.decode(id: String) = Json.parseToJsonElement(this).jsonObject.change(id)

internal fun Change.fields() = json(
    "title" to string(book.title),
    "description" to string(book.description),
    "cabinet" to string(book.cabinet),
    "shelf" to string(book.shelf),
    "row" to string(book.row),
    "createdAt" to integer(book.createdAt),
    "photoIds" to
        json("arrayValue" to json("values" to JsonArray(book.photoUrls.map(::string)))),
    "deletedAt" to if (deleted) integer(1) else json("nullValue" to null),
)

internal fun JsonObject.change(id: String): Change {
    val photos = getValue("photoIds")
        .jsonObject
        .getValue("arrayValue")
        .jsonObject["values"]
        ?.jsonArray
        .orEmpty()
        .map {
            it.jsonObject.text("stringValue")
        }
    require(
        photos.all {
            photoIdPattern.matches(it)
        }
    )

    return Change(
        book = Book(
            id = id,
            title = field("title"),
            description = field("description"),
            photoUrls = photos,
            cabinet = field("cabinet"),
            shelf = field("shelf"),
            row = field("row"),
            createdAt = field("createdAt").toLong(),
        ),
        deleted = "nullValue" !in getValue("deletedAt").jsonObject,
    )
}

package com.orionst.homebookkeeper.feature.sync.data

import com.orionst.homebookkeeper.core.network.Firestore
import com.orionst.homebookkeeper.core.network.integer
import com.orionst.homebookkeeper.core.network.string
import com.orionst.homebookkeeper.feature.sync.domain.BookVersion
import com.orionst.homebookkeeper.feature.sync.domain.IncomingRevision
import com.orionst.homebookkeeper.feature.sync.domain.OutgoingChange
import com.orionst.homebookkeeper.feature.sync.domain.RemoteBooks
import com.orionst.homebookkeeper.feature.sync.domain.SyncPosition
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

internal class BookRemote(private val db: Firestore, family: String) : RemoteBooks {
    private val path = "families/$family/books"

    override suspend fun page(after: SyncPosition?, size: Int): List<IncomingRevision> = db.query(
        path = path,
        after = after?.let {
            it.timestamp to it.id
        },
        pageSize = size,
    )
        .map { document ->
            IncomingRevision(
                change = document.fields.change(document.id),
                version = BookVersion(
                    number = document.value("revision").toLong(),
                    updateTime = document.version,
                ),
                operation = document.value("operation"),
                position = SyncPosition(timestamp = document.value("updatedAt"), id = document.id),
            )
        }

    override suspend fun publish(entry: OutgoingChange) {
        val (change, operation, previous) = entry
        val timestamps =
            if (change.deleted) arrayOf("updatedAt", "deletedAt") else arrayOf("updatedAt")

        val fields = buildJsonObject {
            change.fields().forEach { (key, value) ->
                if (!change.deleted || key != "deletedAt") put(key, value)
            }
            put("revision", integer((previous?.number ?: 0) + 1))
            put("updatedBy", string(db.uid))
            put("operation", string(operation))
        }
        db.commit(
            db.write(
                path = "$path/${change.book.id}",
                fields = fields,
                version = previous?.updateTime,
                timestamps = timestamps,
            )
        )
    }
}

package com.orionst.homebookkeeper.feature.photos.data

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.core.network.Firestore
import com.orionst.homebookkeeper.core.network.json
import kotlin.io.encoding.Base64

internal interface PhotoRemoteDataSource {
    suspend fun store(hash: String, data: ByteArray)

    suspend fun load(hash: String): ByteArray
}

internal class FirestorePhotos(private val db: Firestore, family: String) : PhotoRemoteDataSource {
    private val path = "families/$family/photos"

    override suspend fun store(hash: String, data: ByteArray) {
        val fields = json("content" to json("bytesValue" to Base64.encode(data)))
        try {
            db.commit(db.write("$path/$hash", fields))
        } catch (failure: LibraryFailure) {
            if (
                failure.problem !in setOf(Problem.Invalid, Problem.Access) ||
                    !load(hash).contentEquals(data)
            ) {
                throw failure
            }
        }
    }

    override suspend fun load(hash: String): ByteArray {
        val document = db.get("$path/$hash") ?: throw LibraryFailure(Problem.Storage)
        return Base64.decode(document.value("content"))
    }
}

package com.orionst.homebookkeeper.feature.auth.data

interface SessionVault {
    suspend fun read(): String?

    suspend fun write(value: String?)
}

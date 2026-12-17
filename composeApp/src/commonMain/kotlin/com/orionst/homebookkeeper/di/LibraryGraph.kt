package com.orionst.homebookkeeper.di

import com.orionst.homebookkeeper.core.database.LibraryDatabase
import com.orionst.homebookkeeper.core.network.FirebaseConfig
import com.orionst.homebookkeeper.core.network.FirebaseHttp
import com.orionst.homebookkeeper.core.network.Firestore
import com.orionst.homebookkeeper.feature.auth.data.FirebaseAuth
import com.orionst.homebookkeeper.feature.auth.data.SessionVault
import com.orionst.homebookkeeper.feature.auth.domain.Account
import com.orionst.homebookkeeper.feature.family.data.FamilyStore
import com.orionst.homebookkeeper.feature.photos.data.PhotoFiles
import com.orionst.homebookkeeper.feature.sync.domain.LibraryLifecycle
import com.orionst.homebookkeeper.feature.sync.domain.LibraryWorkspace
import com.orionst.homebookkeeper.feature.sync.domain.SyncLoop
import com.orionst.homebookkeeper.feature.sync.domain.Workspace
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout

interface LibraryPlatform {
    val vault: SessionVault
    val photos: PhotoFiles

    fun database(name: String): LibraryDatabase

    fun scheduleBackground() {}
}

internal fun firebaseClient() = HttpClient(OkHttp) {
    install(HttpTimeout) {
        requestTimeoutMillis = 30_000
    }
}

class LibraryGraph
internal constructor(
    platform: LibraryPlatform,
    config: FirebaseConfig,
    private val client: HttpClient,
) : AutoCloseable {
    constructor(platform: LibraryPlatform) : this(platform, FirebaseConfig(), firebaseClient())

    companion object {
        fun androidEmulator(platform: LibraryPlatform): LibraryGraph {
            val auth = "http://127.0.0.1:9099"
            val config = FirebaseConfig(
                project = "demo-homebookkeeper",
                apiKey = "demo-key",
                authHost = "$auth/identitytoolkit.googleapis.com",
                tokenHost = "$auth/securetoken.googleapis.com",
                databaseHost = "http://127.0.0.1:8080",
            )
            return LibraryGraph(
                platform = platform,
                config = config,
                client = firebaseClient(),
            )
        }
    }

    private val http = FirebaseHttp(config, client)
    private val sessions = FirebaseAuth(http, platform.vault)
    private val loop = SyncLoop()

    private fun remote(user: Account) = Firestore(http = http, uid = user.uid) {
        sessions.token(user.uid)
    }

    private val libraries =
        LibraryFactory(database = platform::database, files = platform.photos, remote = ::remote) {
            platform.scheduleBackground()
            loop.request()
        }

    private val controller = LibraryWorkspace(
        sessions = sessions,
        libraries = libraries,
        familyRepository = { user ->
            FamilyStore(remote(user), user)
        },
        loop = loop,
    )

    val workspace: Workspace = controller
    internal val lifecycle: LibraryLifecycle = controller

    suspend fun initialize() = controller.initialize()

    suspend fun runOnce() = controller.runOnce()

    override fun close() {
        client.close()
        libraries.close()
    }
}

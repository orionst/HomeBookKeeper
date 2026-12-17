package com.orionst.homebookkeeper

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.core.network.FirebaseConfig
import com.orionst.homebookkeeper.core.network.FirebaseHttp
import com.orionst.homebookkeeper.core.network.Firestore
import com.orionst.homebookkeeper.core.network.json
import com.orionst.homebookkeeper.core.network.text
import com.orionst.homebookkeeper.di.LibraryGraph
import com.orionst.homebookkeeper.di.LibraryPlatform
import com.orionst.homebookkeeper.di.firebaseClient
import com.orionst.homebookkeeper.feature.auth.data.FirebaseAuth
import com.orionst.homebookkeeper.feature.auth.data.SessionVault
import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.sync.domain.Field
import com.orionst.homebookkeeper.feature.sync.domain.Status
import java.awt.image.BufferedImage
import java.io.File
import java.net.URI
import java.nio.file.Files
import java.util.UUID
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assume.assumeTrue

class CloudIntegrationTest {
    private val project = "demo-homebookkeeper"
    private val host = "http://127.0.0.1:9099"
    private val config = FirebaseConfig(
        project,
        "demo-key",
        "$host/identitytoolkit.googleapis.com",
        "$host/securetoken.googleapis.com",
        "http://127.0.0.1:8080",
    )
    private val suffix = UUID.randomUUID().toString()
    private val password = System.getenv("HBK_BRIDGE") ?: UUID.randomUUID().toString()

    private class Device(val root: File) : LibraryPlatform by DesktopPlatform(root) {
        var session: String? = null
        override val vault = object : SessionVault {
            override suspend fun read() = session

            override suspend fun write(value: String?) {
                session = value
            }
        }
    }

    private fun graph(device: Device) = LibraryGraph(device, config, firebaseClient())

    private suspend fun register(graph: LibraryGraph, email: String) {
        graph.initialize()
        graph.workspace.signIn(email, password, true)
        val codes = Json.parseToJsonElement(
            URI("$host/emulator/v1/projects/$project/oobCodes").toURL().readText()
        )
            .jsonObject
            .getValue("oobCodes")
            .jsonArray
        val code = codes
            .last {
                it.jsonObject.text("email") == email
            }
            .jsonObject
            .text("oobCode")
        firebaseClient().use {
            FirebaseHttp(config, it)
                .request(
                    "${config.authHost}/v1/accounts:update?key=demo-key",
                    json("oobCode" to code),
                )
        }
        graph.workspace.verify()
    }

    private val LibraryGraph.active
        get() = checkNotNull(workspace.library.value)

    private suspend fun LibraryGraph.exchange() {
        assertNull(runOnce())
        assertEquals(Status.Synced, active.sync?.state?.value?.status)
    }

    @Test
    fun desktopToAndroid() = runBlocking {
        val run = System.getenv("HBK_BRIDGE")
        assumeTrue(!run.isNullOrBlank())
        val root = Files.createTempDirectory("bridge").toFile()
        try {
            graph(Device(root)).use { desktop ->
                register(desktop, "bridge-$run@example.org")
                desktop.workspace.createFamily("Cross-platform")
                val image = File(root, "cover.jpg")
                ImageIO.write(BufferedImage(320, 320, BufferedImage.TYPE_INT_RGB), "jpg", image)
                val save = desktop.active.saveBook
                save(
                        Book(id = "bridge", title = "Desktop"),
                        listOf(image.toPath().toUri().toString()),
                    )
                    .getOrThrow()
                desktop.exchange()
                System.getenv("HBK_READY")?.let {
                    File(it).writeText("ready")
                }
                kotlinx.coroutines.withTimeout(120_000) {
                    while (true) {
                        kotlinx.coroutines.delay(1000)
                        desktop.exchange()
                        val book = assertNotNull(desktop.active.getBook("bridge"))
                        if (book.title == "Android") {
                            assertEquals(2, book.photoUrls.size)
                            assertNotNull(
                                withTimeout(15_000) {
                                    desktop.active.resolvePhotoUri(book.photoUrls.last())
                                }
                            )
                            break
                        }
                    }
                }
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun familySync() = runBlocking {
        assumeTrue(System.getenv("HBK_EMULATORS") == "1")
        val root = Files.createTempDirectory("sync").toFile()
        val first = Device(File(root, "a"))
        val second = Device(File(root, "b"))
        val email = "member-$suffix@example.org"
        val book = Book(title = "Книга")
        try {
            graph(first).use { owner ->
                register(owner, "owner-$suffix@example.org")
                owner.workspace.createFamily("Family")
                owner.workspace.inviteMember(email)
                assertFailsWith<LibraryFailure> {
                    owner.workspace.inviteMember(email)
                }
                val ownerFamily = checkNotNull(owner.workspace.family.value).id
                val third = Device(File(root, "stranger"))
                graph(third).use { stranger ->
                    register(stranger, "other-$suffix@example.org")
                    assertTrue(stranger.workspace.invitations.value.isEmpty())
                    val uid = checkNotNull(stranger.workspace.account.value).uid
                    firebaseClient().use { client ->
                        val http = FirebaseHttp(config, client)
                        val auth = FirebaseAuth(http, third.vault)
                        auth.restore()
                        val db = Firestore(http, uid) {
                            auth.token(uid)
                        }
                        val error = assertFailsWith<LibraryFailure> {
                            db.query("families/$ownerFamily/books")
                        }
                        assertEquals(Problem.Access, error.problem)
                    }
                    stranger.workspace.logout()
                    assertNull(stranger.workspace.account.value)
                }
                graph(second).use { member ->
                    register(member, email)
                    member.workspace.respondTo(member.workspace.invitations.value.single(), true)
                    val image = File(root, "test.jpg")
                    ImageIO.write(BufferedImage(400, 400, BufferedImage.TYPE_INT_RGB), "jpg", image)
                    val save = owner.active.saveBook
                    save(book, listOf(image.toPath().toUri().toString())).getOrThrow()
                    owner.exchange()
                    member.exchange()
                    val copy = assertNotNull(member.active.getBook(book.id))
                    val hash = copy.photoUrls.single()
                    val photoUri = withTimeout(15_000) {
                        member.active.resolvePhotoUri(hash)
                    }
                    assertTrue(File(URI(photoUri)).exists())
                    member.active.saveBook(copy.copy(shelf = "3"), original = copy).getOrThrow()
                    owner.active.saveBook(copy.copy(title = "Новое"), original = copy).getOrThrow()
                    owner.exchange()
                }
                val unreachable = config.copy(databaseHost = "http://127.0.0.1:1")
                LibraryGraph(second, unreachable, firebaseClient()).use { offline ->
                    assertEquals(Problem.Offline, offline.runOnce())
                    val status = checkNotNull(offline.active.sync).state.value
                    assertEquals(Status.Offline, status.status)
                    assertEquals(1, status.pending)
                    val saved = assertNotNull(offline.active.getBook(book.id))
                    assertEquals("3", saved.shelf)
                    val cover = withTimeout(15_000) {
                        offline.active.resolvePhotoUri(saved.photoUrls.single())
                    }
                    assertTrue(File(URI(cover)).isFile)
                    offline.active
                        .saveBook(saved.copy(cabinet = "A"), original = saved)
                        .getOrThrow()
                }
                graph(second).use { member ->
                    member.exchange()
                    owner.exchange()
                    val merged = assertNotNull(owner.active.getBook(book.id))
                    assertEquals("3", merged.shelf)
                    assertEquals("A", merged.cabinet)
                    assertEquals("Новое", merged.title)
                    owner.active.saveBook(merged.copy(title = "A"), original = merged).getOrThrow()
                    member.active.saveBook(merged.copy(title = "B"), original = merged).getOrThrow()
                    owner.exchange()
                    member.runOnce()
                    val sync = checkNotNull(member.active.sync)
                    val conflict = sync.state.value.conflicts.single()
                    assertEquals(setOf(Field.Title), conflict.fields)
                    sync.resolve(conflict, emptySet())
                    member.exchange()
                    owner.exchange()
                    assertEquals("B", owner.active.getBook(book.id)?.title)
                    member.active.deleteBook(assertNotNull(member.active.getBook(book.id)))
                    member.exchange()
                    owner.exchange()
                    assertNull(owner.active.getBook(book.id))
                    assertFailsWith<LibraryFailure> {
                        member.workspace.inviteMember("third@example.org")
                    }
                    owner.workspace.removeMember(checkNotNull(member.workspace.account.value).uid)
                    assertEquals(Problem.Access, member.runOnce())
                    assertNull(member.active.sync)
                    assertTrue(member.workspace.invitations.value.isEmpty())
                }
            }
        } finally {
            root.deleteRecursively()
        }
    }
}

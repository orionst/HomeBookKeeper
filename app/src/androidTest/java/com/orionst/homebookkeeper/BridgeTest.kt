package com.orionst.homebookkeeper

import android.graphics.Bitmap
import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import com.orionst.homebookkeeper.di.AndroidPlatform
import com.orionst.homebookkeeper.di.LibraryGraph
import com.orionst.homebookkeeper.di.LibraryPlatform
import com.orionst.homebookkeeper.feature.auth.data.SessionVault
import java.io.File
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Test

class BridgeTest {
    @Test
    fun androidToDesktop() = runBlocking {
        val run = InstrumentationRegistry.getArguments().getString("bridge")
        assumeTrue(!run.isNullOrBlank())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val device = object : LibraryPlatform by AndroidPlatform(context) {
            override val vault = object : SessionVault {
                override suspend fun read(): String? = null

                override suspend fun write(value: String?) = Unit
            }

            override fun scheduleBackground() = Unit
        }
        LibraryGraph.androidEmulator(device).use { graph ->
            graph.initialize()
            graph.workspace.signIn("bridge-$run@example.org", checkNotNull(run), false)
            assertNull(graph.runOnce())
            val library = checkNotNull(graph.workspace.library.value)
            val book = checkNotNull(library.getBook("bridge"))
            assertEquals("Desktop", book.title)
            assertNotNull(
                withTimeout(15_000) {
                    library.resolvePhotoUri(book.photoUrls.single())
                },
            )
            val image = File.createTempFile("android", ".jpg", context.cacheDir)
            image.outputStream().use {
                Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
                    .compress(Bitmap.CompressFormat.JPEG, 90, it)
            }
            library
                .saveBook(
                    book.copy(title = "Android"),
                    listOf(Uri.fromFile(image).toString()),
                    book,
                )
                .getOrThrow()
            assertNull(graph.runOnce())
        }
    }
}

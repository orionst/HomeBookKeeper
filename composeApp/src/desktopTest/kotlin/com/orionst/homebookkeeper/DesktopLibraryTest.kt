package com.orionst.homebookkeeper

import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.scanner.data.DesktopRecognizer
import java.awt.Color
import java.awt.Font
import java.awt.image.BufferedImage
import java.io.File
import java.net.URI
import java.nio.file.Files
import javax.imageio.ImageIO
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class DesktopLibraryTest {
    private val root = Files.createTempDirectory("library-test").toFile()
    private val source = File(root, "Обложка 1.png")

    @AfterTest
    fun cleanUp() {
        root.deleteRecursively()
    }

    @Test
    fun importedPhotoAndEditsSurviveReopen() = runBlocking {
        source.writeText("photo")
        val input = source.toPath().toUri().toString()
        val book = Book(title = "Книга", photoUrls = listOf(input))
        DesktopLibrary(root).use {
            val save = it.saveBook
            val saved = save(book, book.photoUrls).getOrThrow()
            val updated = save(saved.copy(shelf = "3"), saved.photoUrls).getOrThrow()
            assertEquals(saved.photoUrls, updated.photoUrls)
        }
        source.delete()
        DesktopLibrary(root).use {
            val stored = assertNotNull(it.books.getBookById(book.id))
            assertEquals("3", stored.shelf)
            assertEquals("photo", File(URI(stored.photoUrls.single())).readText())
            it.books.deleteBook(stored.id)
            assertNull(it.books.getBookById(book.id))
        }
    }

    @Test
    fun bundledRecognizerReadsCyrillic() = runBlocking {
        val image = BufferedImage(900, 220, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()
        graphics.color = Color.WHITE
        graphics.fillRect(0, 0, image.width, image.height)
        graphics.color = Color.BLACK
        graphics.font = Font("SansSerif", Font.BOLD, 90)
        graphics.drawString("БИБЛИОТЕКА", 40, 140)
        graphics.dispose()
        ImageIO.write(image, "png", source)
        val text =
            DesktopRecognizer(root).recognizeTextFromUriString(source.toPath().toUri().toString())
        assertTrue(text.candidateTitle.contains("БИБЛИОТЕКА"), text.rawText)
    }
}

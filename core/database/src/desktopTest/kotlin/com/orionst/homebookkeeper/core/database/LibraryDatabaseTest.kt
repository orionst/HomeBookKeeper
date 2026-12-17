package com.orionst.homebookkeeper.core.database

import com.orionst.homebookkeeper.core.database.book.BookRecord
import com.orionst.homebookkeeper.core.database.sync.PendingRecord
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class LibraryDatabaseTest {
    private val directory = Files.createTempDirectory("library-database").toFile()
    private val database = openLibraryDatabase(directory.resolve("library.db"))

    private val book = BookRecord(
        id = "book",
        title = "Title",
        description = "",
        photoUrls = listOf("cover"),
        cabinet = "",
        shelf = "",
        row = "",
        createdAt = 1,
    )

    @AfterTest
    fun closeDatabase() {
        database.close()
        directory.deleteRecursively()
    }

    @Test
    fun transactionCommitsAllWrites() = runTest {
        database.transaction {
            database.books.save(book)
            database.sync.enqueue(PendingRecord(id = book.id, operation = "op", body = "{}"))
        }

        assertEquals(book, database.books.book(book.id))
        assertEquals(1, database.sync.pendingCount())
    }

    @Test
    fun failedTransactionRollsBackAllWrites() = runTest {
        assertFailsWith<IllegalStateException> {
            database.transaction {
                database.books.save(book)
                database.sync.enqueue(PendingRecord(id = book.id, operation = "op", body = "{}"))
                throw IllegalStateException()
            }
        }

        assertNull(database.books.book(book.id))
        assertEquals(0, database.sync.pendingCount())
    }
}

package com.orionst.homebookkeeper

import com.orionst.homebookkeeper.di.DATABASE_NAME
import com.orionst.homebookkeeper.feature.books.data.repository.LocalBookRepository
import com.orionst.homebookkeeper.feature.books.domain.usecase.SaveBookWithPhotosUseCase
import java.io.File

internal class DesktopLibrary(private val root: File) : AutoCloseable {
    private val platform = DesktopPlatform(root)
    private val database = platform.database(DATABASE_NAME)
    val books = LocalBookRepository(database.books)
    val saveBook = SaveBookWithPhotosUseCase(books, platform.photos)

    override fun close() = database.close()
}

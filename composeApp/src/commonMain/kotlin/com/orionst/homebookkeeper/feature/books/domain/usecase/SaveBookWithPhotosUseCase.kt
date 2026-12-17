package com.orionst.homebookkeeper.feature.books.domain.usecase

import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.books.domain.repository.BookRepository
import com.orionst.homebookkeeper.feature.photos.domain.PhotoImporter

class SaveBookWithPhotosUseCase(
    private val bookRepository: BookRepository,
    private val photos: PhotoImporter,
) {
    suspend operator fun invoke(
        book: Book,
        rawPhotoUris: List<String> = emptyList(),
        original: Book? = null,
    ): Result<Book> {
        return try {
            require(book.title.isNotBlank())
            val importedPhotos = mutableListOf<String>()
            for (uri in rawPhotoUris) {
                val imported = photos.importPhoto(uri)
                importedPhotos.add(imported)
            }
            val finalPhotos = if (rawPhotoUris.isNotEmpty()) {
                (book.photoUrls.filterNot { it in rawPhotoUris } + importedPhotos).distinct()
            } else {
                book.photoUrls
            }
            val bookToSave = book.copy(photoUrls = finalPhotos)
            Result.success(bookRepository.saveBook(bookToSave, original))
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

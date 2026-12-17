package com.orionst.homebookkeeper.di

import com.orionst.homebookkeeper.core.database.LibraryDatabase
import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.core.network.Firestore
import com.orionst.homebookkeeper.feature.auth.domain.Account
import com.orionst.homebookkeeper.feature.books.data.repository.LocalBookRepository
import com.orionst.homebookkeeper.feature.books.domain.repository.BookRepository
import com.orionst.homebookkeeper.feature.books.domain.usecase.DeleteBookUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.GetBookUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.ObserveBooksUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.SaveBookWithPhotosUseCase
import com.orionst.homebookkeeper.feature.family.data.FamilyStore
import com.orionst.homebookkeeper.feature.family.data.toDomain
import com.orionst.homebookkeeper.feature.family.data.toRecord
import com.orionst.homebookkeeper.feature.family.domain.Family
import com.orionst.homebookkeeper.feature.photos.data.FirestorePhotos
import com.orionst.homebookkeeper.feature.photos.data.LocalPhotoRepository
import com.orionst.homebookkeeper.feature.photos.data.PhotoFiles
import com.orionst.homebookkeeper.feature.photos.data.Photos
import com.orionst.homebookkeeper.feature.photos.domain.PhotoImporter
import com.orionst.homebookkeeper.feature.photos.domain.PhotoRepository
import com.orionst.homebookkeeper.feature.photos.domain.ResolvePhotoUriUseCase
import com.orionst.homebookkeeper.feature.sync.data.BookRemote
import com.orionst.homebookkeeper.feature.sync.data.LocalSyncStore
import com.orionst.homebookkeeper.feature.sync.data.SyncedBooks
import com.orionst.homebookkeeper.feature.sync.domain.Library
import com.orionst.homebookkeeper.feature.sync.domain.LibraryStore
import com.orionst.homebookkeeper.feature.sync.domain.SyncCoordinator
import com.orionst.homebookkeeper.feature.sync.domain.SyncEngine
import okio.ByteString.Companion.encodeUtf8

internal const val DATABASE_NAME = "library-local.db"

internal class LibraryFactory(
    private val database: (String) -> LibraryDatabase,
    private val files: PhotoFiles,
    private val remote: (Account) -> Firestore,
    private val schedule: () -> Unit,
) : LibraryStore, AutoCloseable {
    private val databases = mutableMapOf<String, LibraryDatabase>()

    override fun keyFor(user: Account?): String {
        val family = user?.family
        return if (user != null && family != null) {
            "${user.uid}:$family".encodeUtf8().sha256().hex()
        } else {
            "local"
        }
    }

    override fun open(user: Account?): Library {
        val key = keyFor(user)
        val familyId = user?.family
        val db = databases.getOrPut(key) {
            database(if (familyId == null) DATABASE_NAME else "library-$key.db")
        }
        val local = LocalBookRepository(db.books)
        return if (user != null && familyId != null) {
            val firestore = remote(user)
            val photos = Photos(
                files = files,
                directory = files.cache / key,
                local = db.photos,
                remote = FirestorePhotos(db = firestore, family = familyId),
            )
            val family = FamilyStore(firestore, user)

            val store = LocalSyncStore(db)
            val engine = SyncEngine(
                store = store,
                remote = BookRemote(firestore, familyId),
                uploadPhoto = photos::upload,
                checkAccess = {
                    if (family.membership() != familyId) {
                        throw LibraryFailure(Problem.Access)
                    }
                },
                schedule = schedule,
            )

            val books = SyncedBooks(local = local, store = store, onChanged = engine::changed)
            createLibrary(
                key = key,
                books = books,
                photos = photos,
                importer = photos,
                sync = engine,
            )
        } else {
            createLibrary(
                key = key,
                books = local,
                photos = LocalPhotoRepository,
                importer = files,
            )
        }
    }

    private fun createLibrary(
        key: String,
        books: BookRepository,
        photos: PhotoRepository,
        importer: PhotoImporter,
        sync: SyncCoordinator? = null,
    ) = Library(
        key = key,
        observeBooks = ObserveBooksUseCase(books),
        getBook = GetBookUseCase(books),
        deleteBook = DeleteBookUseCase(books),
        resolvePhotoUri = ResolvePhotoUriUseCase(photos),
        saveBook = SaveBookWithPhotosUseCase(books, importer),
        sync = sync,
    )

    override suspend fun cachedFamily(key: String) =
        databases.getValue(key).family.cachedFamily()?.toDomain()

    override suspend fun rememberFamily(key: String, family: Family) =
        databases.getValue(key).family.rememberFamily(family.toRecord())

    override fun close() {
        databases.values.forEach {
            it.close()
        }
    }
}

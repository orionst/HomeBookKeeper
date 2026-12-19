package com.orionst.homebookkeeper.workspace

import com.orionst.homebookkeeper.feature.books.domain.usecase.DeleteBookUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.GetBookUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.ObserveBooksUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.SaveBookWithPhotosUseCase
import com.orionst.homebookkeeper.feature.photos.domain.ResolvePhotoUriUseCase
import com.orionst.homebookkeeper.feature.sync.domain.SyncCoordinator

class Library(
    val key: String,
    val observeBooks: ObserveBooksUseCase,
    val getBook: GetBookUseCase,
    val deleteBook: DeleteBookUseCase,
    val resolvePhotoUri: ResolvePhotoUriUseCase,
    val saveBook: SaveBookWithPhotosUseCase,
    val sync: SyncCoordinator? = null,
)

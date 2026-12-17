package com.orionst.homebookkeeper.feature.sync.domain

import com.orionst.homebookkeeper.core.domain.Problem
import com.orionst.homebookkeeper.feature.books.domain.usecase.DeleteBookUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.GetBookUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.ObserveBooksUseCase
import com.orionst.homebookkeeper.feature.books.domain.usecase.SaveBookWithPhotosUseCase
import com.orionst.homebookkeeper.feature.photos.domain.ResolvePhotoUriUseCase
import kotlinx.coroutines.flow.StateFlow

enum class Status {
    LocalOnly,
    Synced,
    Syncing,
    Offline,
    Pending,
    Conflict,
    Error,
}

data class SyncState(
    val status: Status = Status.LocalOnly,
    val pending: Int = 0,
    val conflicts: List<Conflict> = emptyList(),
    val error: Problem? = null,
    val lastSuccess: Long? = null,
)

interface SyncCoordinator {
    val state: StateFlow<SyncState>

    suspend fun synchronize()

    suspend fun resolve(conflict: Conflict, preferRemote: Set<Field>)
}

class Library(
    val key: String,
    val observeBooks: ObserveBooksUseCase,
    val getBook: GetBookUseCase,
    val deleteBook: DeleteBookUseCase,
    val resolvePhotoUri: ResolvePhotoUriUseCase,
    val saveBook: SaveBookWithPhotosUseCase,
    val sync: SyncCoordinator? = null,
)

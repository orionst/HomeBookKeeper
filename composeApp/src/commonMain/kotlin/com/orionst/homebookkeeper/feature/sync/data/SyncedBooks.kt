package com.orionst.homebookkeeper.feature.sync.data

import com.orionst.homebookkeeper.feature.books.domain.model.Book
import com.orionst.homebookkeeper.feature.books.domain.repository.BookRepository
import com.orionst.homebookkeeper.feature.sync.domain.Change

internal class SyncedBooks(
    private val local: BookRepository,
    private val store: LocalSyncStore,
    private val onChanged: () -> Unit,
) : BookRepository by local {
    override suspend fun saveBook(book: Book, original: Book?): Book {
        val saved = store.saveDraft(
            Change(book),
            original?.let {
                Change(it)
            },
        )
        onChanged()
        return saved.book
    }

    override suspend fun deleteBook(id: String, original: Book?) {
        val existing = original ?: local.getBookById(id)
        if (existing != null) {
            store.saveDraft(
                Change(existing, deleted = true),
                original?.let {
                    Change(it)
                },
            )
            onChanged()
        }
    }
}

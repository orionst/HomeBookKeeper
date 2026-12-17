package com.orionst.homebookkeeper.feature.sync.domain

import com.orionst.homebookkeeper.feature.books.domain.model.Book

enum class Field {
    Title,
    Description,
    Cabinet,
    Shelf,
    Row,
    Deletion,
}

data class Change(val book: Book, val deleted: Boolean = false)

data class Merge(val change: Change, val conflicts: Set<Field> = emptySet())

data class Conflict(val base: Change?, val local: Change, val remote: Change, val version: String) {
    val fields
        get() = mergeBooks(base, local, remote).conflicts
}

fun mergeBooks(
    base: Change?,
    local: Change,
    remote: Change,
    preferRemote: Set<Field> = emptySet(),
): Merge {
    return when {
        local == base || local == remote -> Merge(remote)
        remote == base -> Merge(local)
        remote.deleted && local.deleted -> Merge(remote)
        remote.deleted != local.deleted -> {
            Merge(
                change = if (Field.Deletion in preferRemote) remote else local,
                conflicts = setOf(Field.Deletion),
            )
        }
        else -> {
            val original = base?.book
            val mine = local.book
            val theirs = remote.book
            val conflicts = mutableSetOf<Field>()

            fun choose(field: Field, read: (Book) -> String): String {
                val a = read(mine)
                val b = read(theirs)
                val previous = original?.let(read)
                return when {
                    a == previous -> b
                    b == previous || a == b -> a
                    else -> {
                        conflicts += field
                        if (field in preferRemote) b else a
                    }
                }
            }

            // A removal only affects photos known when the editor opened.
            val removed = original?.photoUrls.orEmpty().filter {
                it !in mine.photoUrls || it !in theirs.photoUrls
            }
            val combined = theirs.copy(
                title = choose(Field.Title, Book::title),
                description = choose(Field.Description, Book::description),
                cabinet = choose(Field.Cabinet, Book::cabinet),
                shelf = choose(Field.Shelf, Book::shelf),
                row = choose(Field.Row, Book::row),
                photoUrls = (theirs.photoUrls + mine.photoUrls).distinct() - removed.toSet(),
            )

            Merge(change = Change(combined), conflicts = conflicts)
        }
    }
}

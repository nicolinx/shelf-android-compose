package com.nicodemus.shelf.data

import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.ReadingStatus
import kotlinx.coroutines.flow.first

// TEMPORARY: fake data so the shelf screen has something to show. Remove in M3.
suspend fun BookRepository.seedIfEmpty() {
    if (observeShelf().first().isNotEmpty()) return

    val now = System.currentTimeMillis()
    seedBooks.forEachIndexed { index, book ->
        addToShelf(book.copy(addedAt = now - index))
    }
}

private val seedBooks = listOf(
    seed("seed-dune", "Dune", "Frank Herbert", ReadingStatus.READING),
    seed("seed-hail-mary", "Project Hail Mary", "Andy Weir", ReadingStatus.WANT_TO_READ),
    seed("seed-atomic-habits", "Atomic Habits", "James Clear", ReadingStatus.DONE),
    seed("seed-pragmatic", "The Pragmatic Programmer", "Andrew Hunt, David Thomas", ReadingStatus.READING),
    seed("seed-piranesi", "Piranesi", "Susanna Clarke", ReadingStatus.WANT_TO_READ)
)

private fun seed(id: String, title: String, author: String, status: ReadingStatus) = Book(
    id = id,
    title = title,
    author = author,
    coverId = null,
    status = status,
    addedAt = 0L
)

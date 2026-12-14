package com.nicodemus.shelf.feature.shelf

import com.nicodemus.shelf.core.model.Book

sealed interface ShelfEvent {
    data class BookRemoved(val book: Book) : ShelfEvent
}

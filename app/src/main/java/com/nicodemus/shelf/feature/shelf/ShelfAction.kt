package com.nicodemus.shelf.feature.shelf

import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.ReadingStatus

sealed interface ShelfAction {
    data class SelectFilter(val status: ReadingStatus?) : ShelfAction
    data class RemoveBook(val book: Book) : ShelfAction
    data class UndoRemove(val book: Book) : ShelfAction
}

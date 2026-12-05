package com.nicodemus.shelf.feature.shelf

import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.ReadingStatus

data class ShelfUiState(
    val books: List<Book> = emptyList(),
    val filter: ReadingStatus? = null,
    val isLoading: Boolean = true
)

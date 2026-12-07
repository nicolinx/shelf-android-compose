package com.nicodemus.shelf.feature.search

import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.model.BookSummary

data class SearchUiState(
    val query: String = "",
    val content: SearchContent = SearchContent.Idle
)

sealed interface SearchContent {
    data object Idle : SearchContent

    data object Loading : SearchContent

    data object Empty : SearchContent

    data class Results(val books: List<BookSummary>) : SearchContent

    data class Failed(val error: AppError) : SearchContent
}

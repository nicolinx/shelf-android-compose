package com.nicodemus.shelf.feature.search

sealed interface SearchAction {
    data class QueryChanged(val text: String) : SearchAction

    data object Retry : SearchAction
}

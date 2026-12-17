package com.nicodemus.shelf.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems

@Composable
fun SearchRoute(onBookClick: (String) -> Unit, viewModel: SearchViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val books = viewModel.results.collectAsLazyPagingItems()
    SearchScreen(state = state, books = books, onAction = viewModel::onAction, onBookClick = onBookClick)
}

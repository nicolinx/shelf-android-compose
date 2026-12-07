package com.nicodemus.shelf.feature.shelf

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ShelfRoute(onBookClick: (String) -> Unit, viewModel: ShelfViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ShelfScreen(state = state, onAction = viewModel::onAction, onBookClick = onBookClick)
}

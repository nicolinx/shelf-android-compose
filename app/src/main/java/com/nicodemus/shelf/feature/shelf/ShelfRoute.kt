package com.nicodemus.shelf.feature.shelf

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nicodemus.shelf.R
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ShelfRoute(onBookClick: (String) -> Unit, viewModel: ShelfViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is ShelfEvent.BookRemoved -> {
                    val result = snackbarHostState.showSnackbar(
                        message = resources.getString(R.string.shelf_removed, event.book.title),
                        actionLabel = resources.getString(R.string.shelf_undo),
                        duration = SnackbarDuration.Short
                    )

                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onAction(ShelfAction.UndoRemove(event.book))
                    }
                }
            }
        }
    }

    ShelfScreen(
        state = state,
        onAction = viewModel::onAction,
        onBookClick = onBookClick,
        snackbarHostState = snackbarHostState
    )
}

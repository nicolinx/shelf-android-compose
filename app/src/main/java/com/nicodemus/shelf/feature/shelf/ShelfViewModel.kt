package com.nicodemus.shelf.feature.shelf

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.ReadingStatus
import com.nicodemus.shelf.data.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ShelfViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: BookRepository
) : ViewModel() {
    private val filter: StateFlow<ReadingStatus?> = savedStateHandle.getStateFlow(FILTER_KEY, null)
    private val _events = Channel<ShelfEvent>(Channel.BUFFERED)
    val events: Flow<ShelfEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<ShelfUiState> = combine(repository.observeShelf(), filter) { books, selected ->
        ShelfUiState(
            books = if (selected == null) books else books.filter { it.status == selected },
            filter = selected,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShelfUiState()
    )

    fun onAction(action: ShelfAction) {
        when (action) {
            is ShelfAction.SelectFilter -> savedStateHandle[FILTER_KEY] = action.status
            is ShelfAction.RemoveBook -> removeBook(action.book)
            is ShelfAction.UndoRemove -> viewModelScope.launch {
                repository.addToShelf(book = action.book)
            }
        }
    }

    private fun removeBook(book: Book) {
        viewModelScope.launch {
            repository.removeFromShelf(book.id)
            _events.send(ShelfEvent.BookRemoved(book))
        }
    }
}

private const val FILTER_KEY = "filter"

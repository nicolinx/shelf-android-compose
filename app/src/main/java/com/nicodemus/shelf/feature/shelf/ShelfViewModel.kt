package com.nicodemus.shelf.feature.shelf

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.ReadingStatus
import com.nicodemus.shelf.core.model.ShelfSortOrder
import com.nicodemus.shelf.data.BookRepository
import com.nicodemus.shelf.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ShelfViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: BookRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {
    private val filter: StateFlow<ReadingStatus?> = savedStateHandle.getStateFlow(FILTER_KEY, null)

    // One-off events (the undo snackbar) go through a Channel so rotation does not replay them.
    private val _events = Channel<ShelfEvent>(Channel.BUFFERED)
    val events: Flow<ShelfEvent> = _events.receiveAsFlow()

    private val sortOrder: Flow<ShelfSortOrder> = settingsRepository.settings
        .map { it.sortOrder }
        .distinctUntilChanged()

    // WhileSubscribed(5000) keeps the Room query alive for 5s after the last collector leaves,
    // so a rotation does not restart it.
    val uiState: StateFlow<ShelfUiState> = combine(
        repository.observeShelf(),
        filter,
        sortOrder
    ) { books, selected, order ->
        ShelfUiState(
            books = books.filter { selected == null || it.status == selected }.sortedFor(order),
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

private fun List<Book>.sortedFor(order: ShelfSortOrder): List<Book> = when (order) {
    ShelfSortOrder.RECENTLY_ADDED -> sortedByDescending { it.addedAt }
    ShelfSortOrder.TITLE -> sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
    ShelfSortOrder.AUTHOR -> sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.author })
}

private const val FILTER_KEY = "filter"

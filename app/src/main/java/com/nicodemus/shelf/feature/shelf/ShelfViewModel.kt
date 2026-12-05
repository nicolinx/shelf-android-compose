package com.nicodemus.shelf.feature.shelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nicodemus.shelf.core.model.ReadingStatus
import com.nicodemus.shelf.data.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ShelfViewModel @Inject constructor(repository: BookRepository) : ViewModel() {
    private val filter = MutableStateFlow<ReadingStatus?>(null)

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
            is ShelfAction.SelectFilter -> filter.value = action.status
        }
    }
}

package com.nicodemus.shelf.feature.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.nicodemus.shelf.core.model.BookSummary
import com.nicodemus.shelf.data.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val DEBOUNCE_MILLIS = 300L
private const val QUERY_KEY = "query"

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: BookRepository
) : ViewModel() {
    // Backed by SavedStateHandle so the text survives process death, not only rotation.
    private val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

    // The text field reads the raw query; only the search itself waits for the debounce.
    private val activeQuery: StateFlow<String> = query
        .debounce(DEBOUNCE_MILLIS)
        .map { it.trim() }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val uiState: StateFlow<SearchUiState> =
        combine(query, activeQuery, ::SearchUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchUiState())

    // flatMapLatest cancels the previous search when the query changes.
    // cachedIn keeps the loaded pages across rotation.
    val results: Flow<PagingData<BookSummary>> = activeQuery
        .flatMapLatest { text ->
            if (text.isEmpty()) flowOf(PagingData.empty()) else repository.searchBooks(text)
        }
        .cachedIn(viewModelScope)

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.QueryChanged -> savedStateHandle[QUERY_KEY] = action.text
        }
    }
}

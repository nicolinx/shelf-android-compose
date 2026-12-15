package com.nicodemus.shelf.feature.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.model.BookSummary
import com.nicodemus.shelf.data.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

private const val DEBOUNCE_MILLIS = 300L

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: BookRepository
) : ViewModel() {
    private val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")
    private val retryCount = MutableStateFlow(0)

    private val content: Flow<SearchContent> = combine(
        query.debounce(DEBOUNCE_MILLIS).map { it.trim() }.distinctUntilChanged(),
        retryCount
    ) { text, _ -> text }
        .flatMapLatest { text -> searchFlow(text) }
        .onStart { emit(SearchContent.Idle) }

    val uiState: StateFlow<SearchUiState> =
        combine(query, content) { text, content -> SearchUiState(query = text, content = content) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = SearchUiState()
            )

    private fun searchFlow(text: String): Flow<SearchContent> = if (text.isEmpty()) {
        flowOf(SearchContent.Idle)
    } else {
        flow {
            emit(SearchContent.Loading)
            emit(repository.search(text).toContent())
        }
    }

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.QueryChanged -> savedStateHandle[QUERY_KEY] = action.text
            SearchAction.Retry -> retryCount.update { it + 1 }
        }
    }
}

private fun AppResult<List<BookSummary>>.toContent(): SearchContent = when (this) {
    is AppResult.Failure -> SearchContent.Failed(error)
    is AppResult.Success -> if (data.isEmpty()) SearchContent.Empty else SearchContent.Results(data)
}

private const val QUERY_KEY = "query"

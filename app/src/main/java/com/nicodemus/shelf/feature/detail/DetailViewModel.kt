package com.nicodemus.shelf.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.BookDetail
import com.nicodemus.shelf.core.model.ReadingStatus
import com.nicodemus.shelf.data.BookRepository
import com.nicodemus.shelf.navigation.DetailDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetailViewModel(
    private val bookId: String,
    private val savedStateHandle: SavedStateHandle,
    private val repository: BookRepository
) : ViewModel() {
    @Inject
    constructor(savedStateHandle: SavedStateHandle, repository: BookRepository) : this(
        bookId = savedStateHandle.toRoute<DetailDestination>().bookId,
        savedStateHandle = savedStateHandle,
        repository = repository
    )

    private val retryCount = MutableStateFlow(0)

    // Status picked before the book is saved. Kept in SavedStateHandle to survive process death.
    private val pendingStatus: StateFlow<ReadingStatus> =
        savedStateHandle.getStateFlow(STATUS_KEY, ReadingStatus.WANT_TO_READ)

    // Emits null while the request runs, then its result. Bumping retryCount restarts it.
    private val refresh: Flow<AppResult<Unit>?> = retryCount.flatMapLatest {
        flow {
            emit(null)
            emit(repository.refreshDetail(bookId))
        }
    }

    val uiState: StateFlow<DetailUiState> = combine(
        repository.observeDetail(bookId),
        refresh,
        repository.observeBook(bookId),
        pendingStatus
    ) { cached, refreshed, saved, pending ->
        DetailUiState(
            // Cached data wins over a failed refresh, so an offline user still sees the book.
            content = when {
                cached != null -> DetailContent.Loaded(cached)
                refreshed is AppResult.Failure -> DetailContent.Failed(refreshed.error)
                else -> DetailContent.Loading
            },
            status = saved?.status ?: pending,
            isSaved = saved != null,
            isRefreshing = refreshed == null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetailUiState()
    )

    fun onAction(action: DetailAction) {
        when (action) {
            is DetailAction.SelectStatus -> selectStatus(status = action.status)
            DetailAction.AddToShelf -> addToShelf()
            DetailAction.RemoveFromShelf -> viewModelScope.launch {
                repository.removeFromShelf(bookId)
            }

            DetailAction.Retry -> retryCount.update { it + 1 }
        }
    }

    private fun selectStatus(status: ReadingStatus) {
        savedStateHandle[STATUS_KEY] = status
        viewModelScope.launch {
            repository.observeBook(bookId).first()?.let { saved ->
                repository.addToShelf(saved.copy(status = status))
            }
        }
    }

    private fun addToShelf() {
        val state = uiState.value
        val detail = (state.content as? DetailContent.Loaded)?.detail ?: return
        viewModelScope.launch {
            repository.addToShelf(detail.toBook(status = state.status, addedAt = System.currentTimeMillis()))
        }
    }
}

private fun AppResult<BookDetail>.toContent(): DetailContent = when (this) {
    is AppResult.Failure -> DetailContent.Failed(error)
    is AppResult.Success -> DetailContent.Loaded(data)
}

private fun BookDetail.toBook(status: ReadingStatus, addedAt: Long) = Book(
    id = id,
    title = title,
    author = author,
    coverId = coverId,
    status = status,
    addedAt = addedAt
)

private const val STATUS_KEY = "pendingStatus"

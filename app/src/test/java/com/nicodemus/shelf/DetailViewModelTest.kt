package com.nicodemus.shelf

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.BookDetail
import com.nicodemus.shelf.core.model.ReadingStatus
import com.nicodemus.shelf.feature.detail.DetailAction
import com.nicodemus.shelf.feature.detail.DetailContent
import com.nicodemus.shelf.feature.detail.DetailUiState
import com.nicodemus.shelf.feature.detail.DetailViewModel
import com.nicodemus.shelf.testing.FakeBookRepository
import com.nicodemus.shelf.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val dune = BookDetail(
        id = "OL1W",
        title = "Dune",
        author = "Frank Herbert",
        description = "A desert planet.",
        coverId = 42
    )
    private val repository = FakeBookRepository()
    private val handle = SavedStateHandle()

    private fun createViewModel() = DetailViewModel(bookId = "OL1W", savedStateHandle = handle, repository = repository)

    @Test
    fun `reads the book id from the route and fetches that book`() = runTest {
        repository.refreshResult = AppResult.Success(dune)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertThat(awaitSettled().content).isEqualTo(DetailContent.Loaded(dune))
        }
        assertThat(repository.refreshRequests).containsExactly("OL1W")
    }

    @Test
    fun `shows the cached copy at once while it revalidates`() = runTest {
        val updated = dune.copy(description = "Updated description.")
        repository.cacheDetail(dune)
        repository.refreshResult = AppResult.Success(updated)
        repository.refreshDelay = 1_000
        val viewModel = createViewModel()

        viewModel.uiState.test {
            var state = awaitItem()
            while (state.content !is DetailContent.Loaded) {
                state = awaitItem()
            }
            assertThat(state.content).isEqualTo(DetailContent.Loaded(dune))
            assertThat(state.isRefreshing).isTrue()

            val fresh = awaitSettled()
            assertThat(fresh.content).isEqualTo(DetailContent.Loaded(updated))
            assertThat(fresh.isRefreshing).isFalse()
        }
    }

    @Test
    fun `keeps the cached copy when the refresh fails`() = runTest {
        repository.cacheDetail(dune)
        repository.refreshResult = AppResult.Failure(AppError.Network)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitSettled()
            assertThat(state.content).isEqualTo(DetailContent.Loaded(dune))
            assertThat(state.isRefreshing).isFalse()
        }
    }

    @Test
    fun `fails when nothing is cached and the refresh fails, then retries`() = runTest {
        repository.refreshResult = AppResult.Failure(AppError.Network)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            var state = awaitItem()
            while (state.content !is DetailContent.Failed) {
                state = awaitItem()
            }
            assertThat(state.content).isEqualTo(DetailContent.Failed(AppError.Network))

            repository.refreshResult = AppResult.Success(dune)
            viewModel.onAction(DetailAction.Retry)

            assertThat(awaitSettled().content).isEqualTo(DetailContent.Loaded(dune))
        }
        assertThat(repository.refreshRequests).hasSize(2)
    }

    @Test
    fun `a book already on the shelf shows its saved status`() = runTest {
        repository.refreshResult = AppResult.Success(dune)
        repository.addToShelf(
            Book(
                id = "OL1W",
                title = "Dune",
                author = "Frank Herbert",
                coverId = 42,
                status = ReadingStatus.DONE,
                addedAt = 1L
            )
        )
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitSettled()

            assertThat(state.isSaved).isTrue()
            assertThat(state.status).isEqualTo(ReadingStatus.DONE)
        }
    }

    @Test
    fun `add to shelf saves the book with the chosen status`() = runTest {
        repository.refreshResult = AppResult.Success(dune)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitSettled()

            viewModel.onAction(DetailAction.SelectStatus(ReadingStatus.READING))

            val picked = awaitItem()
            assertThat(picked.status).isEqualTo(ReadingStatus.READING)
            assertThat(picked.isSaved).isFalse()

            viewModel.onAction(DetailAction.AddToShelf)
            val saved = awaitItem()
            assertThat(saved.isSaved).isTrue()
            assertThat(saved.status).isEqualTo(ReadingStatus.READING)
        }

        val book = repository.observeShelf().first().single()
        assertThat(book.id).isEqualTo("OL1W")
        assertThat(book.title).isEqualTo("Dune")
        assertThat(book.status).isEqualTo(ReadingStatus.READING)
    }

    @Test
    fun `changing status of a saved book updates it in the shelf`() = runTest {
        repository.refreshResult = AppResult.Success(dune)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitSettled()

            viewModel.onAction(DetailAction.AddToShelf)
            assertThat(awaitItem().isSaved).isTrue()

            viewModel.onAction(DetailAction.SelectStatus(ReadingStatus.DONE))
            assertThat(awaitItem().status).isEqualTo(ReadingStatus.DONE)
        }

        assertThat(repository.observeShelf().first().single().status).isEqualTo(ReadingStatus.DONE)
    }

    @Test
    fun `remove from shelf deletes the book`() = runTest {
        repository.refreshResult = AppResult.Success(dune)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitSettled()

            viewModel.onAction(DetailAction.AddToShelf)
            assertThat(awaitItem().isSaved).isTrue()

            viewModel.onAction(DetailAction.RemoveFromShelf)
            assertThat(awaitItem().isSaved).isFalse()
        }

        assertThat(repository.observeShelf().first()).isEmpty()
    }

    @Test
    fun `a status picked before saving survives recreation`() = runTest {
        repository.refreshResult = AppResult.Success(dune)
        createViewModel().onAction(DetailAction.SelectStatus(ReadingStatus.READING))

        val restored = createViewModel()

        restored.uiState.test {
            assertThat(awaitSettled().status).isEqualTo(ReadingStatus.READING)
        }
    }

    @Test
    fun `add to shelf does nothing before the detail is loaded`() = runTest {
        repository.refreshResult = AppResult.Failure(AppError.Network)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            var state = awaitItem()
            while (state.content !is DetailContent.Failed) {
                state = awaitItem()
            }

            viewModel.onAction(DetailAction.AddToShelf)
            expectNoEvents()
        }

        assertThat(repository.observeShelf().first()).isEmpty()
    }

    private suspend fun ReceiveTurbine<DetailUiState>.awaitSettled(): DetailUiState {
        var state = awaitItem()
        while (state.content !is DetailContent.Loaded || state.isRefreshing) {
            state = awaitItem()
        }
        return state
    }
}

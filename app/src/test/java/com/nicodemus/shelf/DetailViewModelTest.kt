package com.nicodemus.shelf

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.BookDetail
import com.nicodemus.shelf.core.model.ReadingStatus
import com.nicodemus.shelf.feature.detail.DetailAction
import com.nicodemus.shelf.feature.detail.DetailContent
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

    private fun createViewModel() = DetailViewModel(bookId = "OL1W", repository = repository)

    @Test
    fun `reads the book id from the route and loads that book`() = runTest {
        repository.detailResult = AppResult.Success(dune)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertThat(awaitItem().content).isEqualTo(DetailContent.Loading)
            assertThat(awaitItem().content).isEqualTo(DetailContent.Loaded(dune))
        }
        assertThat(repository.detailRequests).containsExactly("OL1W")
    }

    @Test
    fun `a book already on the shelf shows its saved status`() = runTest {
        repository.detailResult = AppResult.Success(dune)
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
            var state = awaitItem()
            while (state.content !is DetailContent.Loaded) {
                state = awaitItem()
            }

            assertThat(state.isSaved).isTrue()
            assertThat(state.status).isEqualTo(ReadingStatus.DONE)
        }
    }

    @Test
    fun `failure can be retried`() = runTest {
        repository.detailResult = AppResult.Failure(AppError.Network)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem()
            assertThat(awaitItem().content).isEqualTo(DetailContent.Failed(AppError.Network))

            repository.detailResult = AppResult.Success(dune)
            viewModel.onAction(DetailAction.Retry)

            assertThat(awaitItem().content).isEqualTo(DetailContent.Loading)
            assertThat(awaitItem().content).isEqualTo(DetailContent.Loaded(dune))
        }
        assertThat(repository.detailRequests).hasSize(2)
    }

    @Test
    fun `add to shelf saves the book with the chosen status`() = runTest {
        repository.detailResult = AppResult.Success(dune)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem()
            awaitItem()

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
        repository.detailResult = AppResult.Success(dune)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem()
            awaitItem()

            viewModel.onAction(DetailAction.AddToShelf)
            assertThat(awaitItem().isSaved).isTrue()

            viewModel.onAction(DetailAction.SelectStatus(ReadingStatus.DONE))
            assertThat(awaitItem().status).isEqualTo(ReadingStatus.DONE)
        }

        assertThat(repository.observeShelf().first().single().status).isEqualTo(ReadingStatus.DONE)
    }

    @Test
    fun `remove from shelf deletes the book`() = runTest {
        repository.detailResult = AppResult.Success(dune)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem()
            awaitItem()

            viewModel.onAction(DetailAction.AddToShelf)
            assertThat(awaitItem().isSaved).isTrue()

            viewModel.onAction(DetailAction.RemoveFromShelf)
            assertThat(awaitItem().isSaved).isFalse()
        }

        assertThat(repository.observeShelf().first()).isEmpty()
    }

    @Test
    fun `add to shelf does nothing before the detail is loaded`() = runTest {
        repository.detailResult = AppResult.Failure(AppError.Network)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem()
            awaitItem()

            viewModel.onAction(DetailAction.AddToShelf)
            expectNoEvents()
        }

        assertThat(repository.observeShelf().first()).isEmpty()
    }
}

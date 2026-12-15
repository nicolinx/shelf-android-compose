package com.nicodemus.shelf

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.model.BookSummary
import com.nicodemus.shelf.feature.search.SearchAction
import com.nicodemus.shelf.feature.search.SearchContent
import com.nicodemus.shelf.feature.search.SearchViewModel
import com.nicodemus.shelf.testing.FakeBookRepository
import com.nicodemus.shelf.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {
    @get:Rule
    val mainDispatchRule = MainDispatcherRule()

    private val dune = BookSummary(id = "OL1W", title = "Dune", author = "Frank Herbert", coverId = 42)
    private val repository = FakeBookRepository()

    @Test
    fun `starts idle with empty query`() = runTest {
        val viewModel = SearchViewModel(SavedStateHandle(), repository)

        viewModel.uiState.test {
            val initial = awaitItem()
            assertThat(initial.query).isEmpty()
            assertThat(initial.content).isEqualTo(SearchContent.Idle)
        }
    }

    @Test
    fun `the typed query survives recreation`() = runTest {
        val handle = SavedStateHandle()
        repository.searchResult = AppResult.Success(listOf(dune))
        SearchViewModel(handle, repository).onAction(SearchAction.QueryChanged("dune"))

        val restored = SearchViewModel(handle, repository)

        restored.uiState.test {
            awaitItem()
            assertThat(awaitItem().query).isEqualTo("dune")
            assertThat(awaitItem().content).isEqualTo(SearchContent.Loading)
            assertThat(awaitItem().content).isEqualTo(SearchContent.Results(listOf(dune)))
        }
    }

    @Test
    fun `typing shows loading then results after debounce`() = runTest {
        val viewModel = SearchViewModel(SavedStateHandle(), repository)

        repository.searchResult = AppResult.Success(listOf(dune))
        repository.searchDelays["dune"] = 100

        viewModel.uiState.test {
            awaitItem()

            viewModel.onAction(SearchAction.QueryChanged("dune"))
            val typed = awaitItem()
            assertThat(typed.query).isEqualTo("dune")
            assertThat(typed.content).isEqualTo(SearchContent.Idle)

            assertThat(awaitItem().content).isEqualTo(SearchContent.Loading)
            assertThat(awaitItem().content).isEqualTo(SearchContent.Results(listOf(dune)))
        }
    }

    @Test
    fun `fast typing triggers a single search`() = runTest {
        val viewModel = SearchViewModel(SavedStateHandle(), repository)

        repository.searchResult = AppResult.Success(listOf(dune))

        viewModel.uiState.test {
            awaitItem()

            "dune".indices.forEach { index ->
                viewModel.onAction(SearchAction.QueryChanged("dune".take(index + 1)))
                advanceTimeBy(100)
            }
            advanceUntilIdle()
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(repository.searchedQueries).containsExactly("dune")
    }

    @Test
    fun `blank query never calls the repository`() = runTest {
        val viewModel = SearchViewModel(SavedStateHandle(), repository)

        viewModel.uiState.test {
            awaitItem()

            viewModel.onAction(SearchAction.QueryChanged("   "))
            advanceUntilIdle()
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(repository.searchedQueries).isEmpty()
    }

    @Test
    fun `no matches shows empty`() = runTest {
        val viewModel = SearchViewModel(SavedStateHandle(), repository)

        repository.searchResult = AppResult.Success(emptyList())

        viewModel.uiState.test {
            awaitItem()

            viewModel.onAction(SearchAction.QueryChanged("zzzz"))
            advanceUntilIdle()

            assertThat(expectMostRecentItem().content).isEqualTo(SearchContent.Empty)
        }
    }

    @Test
    fun `failure shows error and retry recovers`() = runTest {
        val viewModel = SearchViewModel(SavedStateHandle(), repository)

        repository.searchResult = AppResult.Failure(AppError.Network)

        viewModel.uiState.test {
            awaitItem()

            viewModel.onAction(SearchAction.QueryChanged("dune"))
            advanceUntilIdle()
            assertThat(expectMostRecentItem().content).isEqualTo(SearchContent.Failed(AppError.Network))

            repository.searchResult = AppResult.Success(listOf(dune))
            viewModel.onAction(SearchAction.Retry)
            advanceUntilIdle()

            assertThat(expectMostRecentItem().content).isEqualTo(SearchContent.Results(listOf(dune)))
        }
    }

    @Test
    fun `a newer query cancels the slow previous request`() = runTest {
        val viewModel = SearchViewModel(SavedStateHandle(), repository)

        val duneResult = AppResult.Success(listOf(dune))
        repository.searchResult = duneResult
        repository.searchDelays["slow"] = 5_000

        viewModel.uiState.test {
            awaitItem()

            viewModel.onAction(SearchAction.QueryChanged("slow"))
            advanceTimeBy(400)

            viewModel.onAction(SearchAction.QueryChanged("fast"))
            advanceUntilIdle()

            val last = expectMostRecentItem()
            assertThat(last.query).isEqualTo("fast")
            assertThat(last.content).isEqualTo(SearchContent.Results(duneResult.data))
        }
        assertThat(repository.searchedQueries).containsExactly("slow", "fast").inOrder()
        assertThat(repository.completedQueries).containsExactly("fast")
    }
}

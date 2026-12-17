package com.nicodemus.shelf

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.feature.search.SearchAction
import com.nicodemus.shelf.feature.search.SearchViewModel
import com.nicodemus.shelf.testing.FakeBookRepository
import com.nicodemus.shelf.testing.MainDispatcherRule
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
class SearchViewModelTest {
    @get:Rule
    val mainDispatchRule = MainDispatcherRule()

    private val repository = FakeBookRepository()

    @Test
    fun `starts with empty query and nothing active`() = runTest {
        val viewModel = SearchViewModel(SavedStateHandle(), repository)

        viewModel.uiState.test {
            val initial = awaitItem()
            assertThat(initial.query).isEmpty()
            assertThat(initial.activeQuery).isEmpty()
        }
    }

    @Test
    fun `the typed query survives recreation`() = runTest {
        val handle = SavedStateHandle()
        SearchViewModel(handle, repository).onAction(SearchAction.QueryChanged("dune"))

        // > ViewModel baru dengan SavedStateHandle yang sama = simulasi proses dibuat ulang.
        val restored = SearchViewModel(handle, repository)

        restored.uiState.test {
            awaitItem()
            assertThat(awaitItem().query).isEqualTo("dune")
            assertThat(awaitItem().activeQuery).isEqualTo("dune")
        }
    }

    @Test
    fun `query becomes active only after the debounce`() = runTest {
        val viewModel = SearchViewModel(SavedStateHandle(), repository)

        viewModel.uiState.test {
            awaitItem()

            viewModel.onAction(SearchAction.QueryChanged("dune"))
            // > Langsung setelah mengetik: `query` sudah berubah, `activeQuery` belum.
            val typed = awaitItem()
            assertThat(typed.query).isEqualTo("dune")
            assertThat(typed.activeQuery).isEmpty()

            // > Setelah debounce: `activeQuery` menyusul.
            assertThat(awaitItem().activeQuery).isEqualTo("dune")
        }
    }

    @Test
    fun `fast typing triggers a single search`() = runTest {
        val viewModel = SearchViewModel(SavedStateHandle(), repository)

        // > `results` baru "hidup" kalau ada yang mengumpulkannya (UI di aplikasi nyata). `backgroundScope` dibatalkan
        // > otomatis saat test selesai, jadi tidak perlu dibersihkan.
        backgroundScope.launch { viewModel.results.collect {} }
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

        backgroundScope.launch { viewModel.results.collect {} }
        viewModel.uiState.test {
            awaitItem()

            viewModel.onAction(SearchAction.QueryChanged("   "))
            advanceUntilIdle()
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(repository.searchedQueries).isEmpty()
    }
}

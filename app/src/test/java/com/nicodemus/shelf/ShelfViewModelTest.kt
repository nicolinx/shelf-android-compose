package com.nicodemus.shelf

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.ReadingStatus
import com.nicodemus.shelf.core.model.ShelfSortOrder
import com.nicodemus.shelf.core.model.UserSettings
import com.nicodemus.shelf.feature.shelf.ShelfAction
import com.nicodemus.shelf.feature.shelf.ShelfEvent
import com.nicodemus.shelf.feature.shelf.ShelfViewModel
import com.nicodemus.shelf.testing.FakeBookRepository
import com.nicodemus.shelf.testing.FakeSettingsRepository
import com.nicodemus.shelf.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class ShelfViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val dune = book("1", "Dune", ReadingStatus.READING)
    private val hailMary = book("2", "Project Hail Mary", ReadingStatus.WANT_TO_READ)

    @Test
    fun `starts loading then shows every book`() = runTest {
        val viewModel = createViewModel(FakeBookRepository(listOf(dune, hailMary)))

        viewModel.uiState.test {
            assertThat(awaitItem().isLoading).isTrue()

            val loaded = awaitItem()
            assertThat(loaded.isLoading).isFalse()
            assertThat(loaded.books).containsExactly(dune, hailMary)
        }
    }

    @Test
    fun `empty shelf is loaded with no books`() = runTest {
        val viewModel = createViewModel(FakeBookRepository())

        viewModel.uiState.test {
            awaitItem()

            val loaded = awaitItem()
            assertThat(loaded.isLoading).isFalse()
            assertThat(loaded.books).isEmpty()
        }
    }

    @Test
    fun `selecting a filter keeps only matching books`() = runTest {
        val viewModel = createViewModel(FakeBookRepository(listOf(dune, hailMary)))

        viewModel.uiState.test {
            awaitItem()
            awaitItem()

            viewModel.onAction(ShelfAction.SelectFilter(ReadingStatus.READING))

            val filtered = awaitItem()
            assertThat(filtered.filter).isEqualTo(ReadingStatus.READING)
            assertThat(filtered.books).containsExactly(dune)
        }
    }

    @Test
    fun `the selected filter survives recreation`() = runTest {
        val handle = SavedStateHandle()
        val repository = FakeBookRepository(listOf(dune, hailMary))
        createViewModel(repository, handle = handle).onAction(ShelfAction.SelectFilter(ReadingStatus.READING))

        val restored = createViewModel(repository, handle = handle)

        restored.uiState.test {
            awaitItem()
            val state = awaitItem()
            assertThat(state.filter).isEqualTo(ReadingStatus.READING)
            assertThat(state.books).containsExactly(dune)
        }
    }

    @Test
    fun `adding a book updates the state`() = runTest {
        val repository = FakeBookRepository(listOf(dune))
        val viewModel = createViewModel(repository)

        viewModel.uiState.test {
            awaitItem()
            awaitItem()

            repository.addToShelf(hailMary)

            assertThat(awaitItem().books).containsExactly(dune, hailMary)
        }
    }

    @Test
    fun `removing a book deletes it and announces the removal`() = runTest {
        val repository = FakeBookRepository(listOf(dune, hailMary))
        val viewModel = createViewModel(repository)

        viewModel.events.test {
            viewModel.onAction(ShelfAction.RemoveBook(dune))

            assertThat(awaitItem()).isEqualTo(ShelfEvent.BookRemoved(dune))
        }
        assertThat(repository.observeShelf().first()).containsExactly(hailMary)
    }

    @Test
    fun `undo puts the same book back`() = runTest {
        val repository = FakeBookRepository(listOf(dune, hailMary))
        val viewModel = createViewModel(repository)

        viewModel.onAction(ShelfAction.RemoveBook(dune))
        advanceUntilIdle()
        viewModel.onAction(ShelfAction.UndoRemove(dune))
        advanceUntilIdle()

        assertThat(repository.observeShelf().first()).containsExactly(dune, hailMary)
    }

    @Test
    fun `books follow the saved sort order`() = runTest {
        val settings = FakeSettingsRepository(UserSettings(sortOrder = ShelfSortOrder.TITLE))
        val viewModel = createViewModel(FakeBookRepository(listOf(hailMary, dune)), settings)

        viewModel.uiState.test {
            awaitItem()
            assertThat(awaitItem().books).containsExactly(dune, hailMary).inOrder()
        }
    }

    @Test
    fun `changing the sort order reorders the shelf`() = runTest {
        val older = book("1", "Anathem", ReadingStatus.DONE, addedAt = 1L)
        val newer = book("2", "Zen and the Art", ReadingStatus.DONE, addedAt = 2L)
        val settings = FakeSettingsRepository()
        val viewModel = createViewModel(FakeBookRepository(listOf(older, newer)), settings)

        viewModel.uiState.test {
            awaitItem()
            assertThat(awaitItem().books).containsExactly(newer, older).inOrder()

            settings.setSortOrder(ShelfSortOrder.TITLE)

            assertThat(awaitItem().books).containsExactly(older, newer).inOrder()
        }
    }

    private fun book(id: String, title: String, status: ReadingStatus, author: String = "Author", addedAt: Long = 0L) =
        Book(
            id = id,
            title = title,
            author = author,
            coverId = null,
            status = status,
            addedAt = addedAt
        )

    private fun createViewModel(
        repository: FakeBookRepository,
        settings: FakeSettingsRepository = FakeSettingsRepository(),
        handle: SavedStateHandle = SavedStateHandle()
    ) = ShelfViewModel(handle, repository, settings)
}

package com.nicodemus.shelf

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.model.ShelfSortOrder
import com.nicodemus.shelf.core.model.ThemeMode
import com.nicodemus.shelf.feature.settings.SettingsAction
import com.nicodemus.shelf.feature.settings.SettingsViewModel
import com.nicodemus.shelf.testing.FakeSettingsRepository
import com.nicodemus.shelf.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeSettingsRepository()

    @Test
    fun `starts loading then shows the saved settings`() = runTest {
        val viewModel = SettingsViewModel(repository)

        viewModel.uiState.test {
            assertThat(awaitItem().isLoading).isTrue()

            val loaded = awaitItem()
            assertThat(loaded.isLoading).isFalse()
            assertThat(loaded.settings.themeMode).isEqualTo(ThemeMode.SYSTEM)
        }
    }

    @Test
    fun `picking a theme saves it`() = runTest {
        val viewModel = SettingsViewModel(repository)

        viewModel.onAction(SettingsAction.SelectThemeMode(ThemeMode.DARK))

        advanceUntilIdle()

        assertThat(repository.settings.first().themeMode).isEqualTo(ThemeMode.DARK)
    }

    @Test
    fun `dynamic color and sort order are saved`() = runTest {
        val viewModel = SettingsViewModel(repository)

        viewModel.onAction(SettingsAction.SetDynamicColor(false))
        viewModel.onAction(SettingsAction.SelectSortOrder(ShelfSortOrder.AUTHOR))
        advanceUntilIdle()

        val saved = repository.settings.first()
        assertThat(saved.dynamicColor).isFalse()
        assertThat(saved.sortOrder).isEqualTo(ShelfSortOrder.AUTHOR)
    }
}

package com.nicodemus.shelf

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.model.ShelfSortOrder
import com.nicodemus.shelf.core.model.ThemeMode
import com.nicodemus.shelf.core.model.UserSettings
import com.nicodemus.shelf.data.DataStoreSettingsRepository
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreSettingsRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun TestScope.dataStore(): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { File(temporaryFolder.root, "test.preferences_pb") }
    )

    @Test
    fun `an empty store gives the defaults`() = runTest {
        val repository = DataStoreSettingsRepository(dataStore())

        assertThat(repository.settings.first()).isEqualTo(UserSettings())
    }

    @Test
    fun `every setting is saved and read back`() = runTest {
        val repository = DataStoreSettingsRepository(dataStore())

        repository.setThemeMode(ThemeMode.DARK)
        repository.setDynamicColor(false)
        repository.setSortOrder(ShelfSortOrder.TITLE)

        assertThat(repository.settings.first()).isEqualTo(
            UserSettings(themeMode = ThemeMode.DARK, dynamicColor = false, sortOrder = ShelfSortOrder.TITLE)
        )
    }

    @Test
    fun `changing one setting leaves the others alone`() = runTest {
        val repository = DataStoreSettingsRepository(dataStore())

        repository.setSortOrder(ShelfSortOrder.AUTHOR)
        repository.setThemeMode(ThemeMode.LIGHT)

        val settings = repository.settings.first()
        assertThat(settings.sortOrder).isEqualTo(ShelfSortOrder.AUTHOR)
        assertThat(settings.themeMode).isEqualTo(ThemeMode.LIGHT)
        assertThat(settings.dynamicColor).isTrue()
    }

    @Test
    fun `an unknown stored value falls back to the default`() = runTest {
        val dataStore = dataStore()
        dataStore.edit { it[stringPreferencesKey("theme_mode")] = "NEON" }

        val repository = DataStoreSettingsRepository(dataStore)

        assertThat(repository.settings.first().themeMode).isEqualTo(ThemeMode.SYSTEM)
    }
}

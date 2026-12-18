package com.nicodemus.shelf.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.nicodemus.shelf.core.model.ShelfSortOrder
import com.nicodemus.shelf.core.model.ThemeMode
import com.nicodemus.shelf.core.model.UserSettings
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val THEME_MODE = stringPreferencesKey("theme_mode")
private val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
private val SORT_ORDER = stringPreferencesKey("sort_order")

class DataStoreSettingsRepository @Inject constructor(private val dataStore: DataStore<Preferences>) :
    SettingsRepository {
    override val settings: Flow<UserSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            val defaults = UserSettings()
            UserSettings(
                themeMode = prefs[THEME_MODE].toEnumOr(defaults.themeMode),
                dynamicColor = prefs[DYNAMIC_COLOR] ?: defaults.dynamicColor,
                sortOrder = prefs[SORT_ORDER].toEnumOr(defaults.sortOrder)
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[DYNAMIC_COLOR] = enabled }
    }

    override suspend fun setSortOrder(order: ShelfSortOrder) {
        dataStore.edit { it[SORT_ORDER] = order.name }
    }
}

private inline fun <reified T : Enum<T>> String?.toEnumOr(default: T): T =
    enumValues<T>().firstOrNull { it.name == this } ?: default

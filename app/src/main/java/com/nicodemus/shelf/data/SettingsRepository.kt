package com.nicodemus.shelf.data

import com.nicodemus.shelf.core.model.ShelfSortOrder
import com.nicodemus.shelf.core.model.ThemeMode
import com.nicodemus.shelf.core.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setDynamicColor(enabled: Boolean)

    suspend fun setSortOrder(order: ShelfSortOrder)
}

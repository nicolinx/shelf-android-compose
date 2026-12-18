package com.nicodemus.shelf.testing

import com.nicodemus.shelf.core.model.ShelfSortOrder
import com.nicodemus.shelf.core.model.ThemeMode
import com.nicodemus.shelf.core.model.UserSettings
import com.nicodemus.shelf.data.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeSettingsRepository(initial: UserSettings = UserSettings()) : SettingsRepository {
    private val state = MutableStateFlow(initial)

    override val settings: Flow<UserSettings> = state

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.update { it.copy(themeMode = mode) }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        state.update { it.copy(dynamicColor = enabled) }
    }

    override suspend fun setSortOrder(order: ShelfSortOrder) {
        state.update { it.copy(sortOrder = order) }
    }
}

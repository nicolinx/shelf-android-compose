package com.nicodemus.shelf.feature.settings

import com.nicodemus.shelf.core.model.ShelfSortOrder
import com.nicodemus.shelf.core.model.ThemeMode

sealed interface SettingsAction {
    data class SelectThemeMode(val mode: ThemeMode) : SettingsAction
    data class SetDynamicColor(val enabled: Boolean) : SettingsAction
    data class SelectSortOrder(val order: ShelfSortOrder) : SettingsAction
}

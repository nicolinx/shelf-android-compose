package com.nicodemus.shelf.feature.settings

import com.nicodemus.shelf.core.model.UserSettings

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val isLoading: Boolean = true
)

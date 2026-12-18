package com.nicodemus.shelf.core.model

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val sortOrder: ShelfSortOrder = ShelfSortOrder.RECENTLY_ADDED
)

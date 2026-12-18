package com.nicodemus.shelf.navigation

import kotlinx.serialization.Serializable

@Serializable
data object ShelfDestination

@Serializable
data object SearchDestination

@Serializable
data object SettingsDestination

@Serializable
data class DetailDestination(val bookId: String)

package com.nicodemus.shelf.feature.detail

import com.nicodemus.shelf.core.model.ReadingStatus

sealed interface DetailAction {
    data class SelectStatus(val status: ReadingStatus) : DetailAction
    data object AddToShelf : DetailAction
    data object RemoveFromShelf : DetailAction
    data object Retry : DetailAction
}

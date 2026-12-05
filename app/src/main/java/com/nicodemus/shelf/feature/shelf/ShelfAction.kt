package com.nicodemus.shelf.feature.shelf

import com.nicodemus.shelf.core.model.ReadingStatus

sealed interface ShelfAction {
    data class SelectFilter(val status: ReadingStatus?) : ShelfAction
}

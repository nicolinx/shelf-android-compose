package com.nicodemus.shelf.feature.detail

import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.model.BookDetail
import com.nicodemus.shelf.core.model.ReadingStatus

data class DetailUiState(
    val content: DetailContent = DetailContent.Loading,
    val status: ReadingStatus = ReadingStatus.WANT_TO_READ,
    val isSaved: Boolean = false,
    val isRefreshing: Boolean = false
)

sealed interface DetailContent {
    data object Loading : DetailContent

    data class Loaded(val detail: BookDetail) : DetailContent

    data class Failed(val error: AppError) : DetailContent
}

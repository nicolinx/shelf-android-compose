package com.nicodemus.shelf.core.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchResponseDto(
    val numFound: Int = 0,
    val docs: List<BookDto> = emptyList()
)

@Serializable
data class BookDto(
    val key: String,
    val title: String,
    @SerialName("author_name") val authorNames: List<String>? = null,
    @SerialName("cover_i") val coverId: Int? = null
)

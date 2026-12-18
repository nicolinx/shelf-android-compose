package com.nicodemus.shelf.core.model

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val coverId: Int?,
    val status: ReadingStatus,
    val addedAt: Long,
    val rating: Int? = null
)

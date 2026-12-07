package com.nicodemus.shelf.core.model

data class BookSummary(
    val id: String,
    val title: String,
    val author: String,
    val coverId: Int?
)

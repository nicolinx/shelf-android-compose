package com.nicodemus.shelf.core.model

data class BookDetail(
    val id: String,
    val title: String,
    val author: String,
    val description: String?,
    val coverId: Int?,
)

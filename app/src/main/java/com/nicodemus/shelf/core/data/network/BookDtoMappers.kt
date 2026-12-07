package com.nicodemus.shelf.core.data.network

import com.nicodemus.shelf.core.model.BookSummary

private const val WORK_KEY_PREFIX = "/works/"
private const val UNKNOWN_AUTHOR = "Unknown author"

fun BookDto.toDomain(): BookSummary = BookSummary(
    id = key.removePrefix(WORK_KEY_PREFIX),
    title = title,
    author = authorNames?.firstOrNull() ?: UNKNOWN_AUTHOR,
    coverId = coverId
)

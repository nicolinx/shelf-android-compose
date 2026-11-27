package com.nicodemus.shelf.core.data.database

import com.nicodemus.shelf.core.model.Book

fun BookEntity.toDomain(): Book = Book(
    id = id,
    title = title,
    author = author,
    coverId = coverId,
    status = status,
    addedAt = addedAt
)

fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title,
    author = author,
    coverId = coverId,
    status = status,
    addedAt = addedAt
)

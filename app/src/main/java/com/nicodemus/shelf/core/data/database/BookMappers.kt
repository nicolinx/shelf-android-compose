package com.nicodemus.shelf.core.data.database

import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.BookDetail

fun BookEntity.toDomain(): Book = Book(
    id = id,
    title = title,
    author = author,
    coverId = coverId,
    status = status,
    addedAt = addedAt,
    rating = rating
)

fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title,
    author = author,
    coverId = coverId,
    status = status,
    addedAt = addedAt,
    rating = rating
)

fun BookDetailEntity.toDomain(): BookDetail = BookDetail(
    id = id,
    title = title,
    author = author,
    description = description,
    coverId = coverId
)

fun BookDetail.toEntity(): BookDetailEntity = BookDetailEntity(
    id = id,
    title = title,
    author = author,
    description = description,
    coverId = coverId
)

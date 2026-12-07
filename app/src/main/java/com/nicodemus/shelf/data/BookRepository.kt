package com.nicodemus.shelf.data

import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.BookSummary
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeShelf(): Flow<List<Book>>

    suspend fun addToShelf(book: Book)

    suspend fun search(query: String): AppResult<List<BookSummary>>
}

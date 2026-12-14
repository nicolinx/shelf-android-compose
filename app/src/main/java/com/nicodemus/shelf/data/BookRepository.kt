package com.nicodemus.shelf.data

import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.BookDetail
import com.nicodemus.shelf.core.model.BookSummary
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeShelf(): Flow<List<Book>>

    fun observeBook(id: String): Flow<Book?>

    suspend fun addToShelf(book: Book)

    suspend fun removeFromShelf(id: String)

    suspend fun search(query: String): AppResult<List<BookSummary>>

    fun observeDetail(id: String): Flow<BookDetail?>

    suspend fun refreshDetail(id: String): AppResult<Unit>
}

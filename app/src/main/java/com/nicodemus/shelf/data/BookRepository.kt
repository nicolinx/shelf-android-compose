package com.nicodemus.shelf.data

import com.nicodemus.shelf.core.model.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeShelf(): Flow<List<Book>>

    suspend fun addToShelf(book: Book)
}

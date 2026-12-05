package com.nicodemus.shelf.testing

import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.data.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeBookRepository(initial: List<Book> = emptyList()) : BookRepository {
    private val shelf = MutableStateFlow(initial)

    override fun observeShelf(): Flow<List<Book>> = shelf

    override suspend fun addToShelf(book: Book) {
        shelf.update { current -> current.filterNot { it.id == book.id } + book }
    }
}

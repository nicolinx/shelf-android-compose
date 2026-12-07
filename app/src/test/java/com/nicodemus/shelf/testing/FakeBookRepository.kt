package com.nicodemus.shelf.testing

import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.BookSummary
import com.nicodemus.shelf.data.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeBookRepository(initial: List<Book> = emptyList()) : BookRepository {
    private val shelf = MutableStateFlow(initial)
    var searchResult: AppResult<List<BookSummary>> = AppResult.Success(emptyList())

    override fun observeShelf(): Flow<List<Book>> = shelf

    override suspend fun addToShelf(book: Book) {
        shelf.update { current -> current.filterNot { it.id == book.id } + book }
    }

    override suspend fun search(query: String): AppResult<List<BookSummary>> = searchResult
}

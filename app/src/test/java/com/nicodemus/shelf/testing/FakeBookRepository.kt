package com.nicodemus.shelf.testing

import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.BookDetail
import com.nicodemus.shelf.core.model.BookSummary
import com.nicodemus.shelf.data.BookRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeBookRepository(initial: List<Book> = emptyList()) : BookRepository {
    private val shelf = MutableStateFlow(initial)

    var searchResult: AppResult<List<BookSummary>> = AppResult.Success(emptyList())
    val searchDelays = mutableMapOf<String, Long>()
    val searchedQueries = mutableListOf<String>()
    val completedQueries = mutableListOf<String>()

    var detailResult: AppResult<BookDetail> = AppResult.Failure(AppError.Unknown)
    val detailRequests = mutableListOf<String>()

    override fun observeShelf(): Flow<List<Book>> = shelf

    override fun observeBook(id: String): Flow<Book?> = shelf.map { books -> books.firstOrNull { it.id == id } }

    override suspend fun addToShelf(book: Book) {
        shelf.update { current -> current.filterNot { it.id == book.id } + book }
    }

    override suspend fun removeFromShelf(id: String) {
        shelf.update { current -> current.filterNot { it.id == id } }
    }

    override suspend fun search(query: String): AppResult<List<BookSummary>> {
        searchedQueries += query
        delay(searchDelays[query] ?: 0L)
        completedQueries += query
        return searchResult
    }

    override suspend fun getBookDetail(id: String): AppResult<BookDetail> {
        detailRequests += id
        return detailResult
    }
}

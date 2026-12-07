package com.nicodemus.shelf.data

import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.common.safeApiCall
import com.nicodemus.shelf.core.data.database.BookDao
import com.nicodemus.shelf.core.data.database.toDomain
import com.nicodemus.shelf.core.data.database.toEntity
import com.nicodemus.shelf.core.data.network.OpenLibraryApi
import com.nicodemus.shelf.core.data.network.toDomain
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.BookSummary
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class OfflineFirstBookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val api: OpenLibraryApi
) : BookRepository {
    override fun observeShelf(): Flow<List<Book>> =
        bookDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addToShelf(book: Book) {
        bookDao.upsert(book.toEntity())
    }

    override suspend fun search(query: String): AppResult<List<BookSummary>> = safeApiCall {
        api.search(query).docs.map { it.toDomain() }
    }
}

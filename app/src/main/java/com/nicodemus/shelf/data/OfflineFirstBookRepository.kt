package com.nicodemus.shelf.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.common.safeApiCall
import com.nicodemus.shelf.core.data.database.BookDao
import com.nicodemus.shelf.core.data.database.toDomain
import com.nicodemus.shelf.core.data.database.toEntity
import com.nicodemus.shelf.core.data.network.OpenLibraryApi
import com.nicodemus.shelf.core.data.network.firstAuthorId
import com.nicodemus.shelf.core.data.network.toDomain
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.BookDetail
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

    override fun observeBook(id: String): Flow<Book?> = bookDao.observeById(id).map { it?.toDomain() }

    override suspend fun addToShelf(book: Book) {
        bookDao.upsert(book.toEntity())
    }

    override suspend fun removeFromShelf(id: String) {
        bookDao.deleteById(id)
    }

    override fun searchBooks(query: String): Flow<PagingData<BookSummary>> = Pager(
        config = PagingConfig(
            pageSize = SEARCH_PAGE_SIZE,
            initialLoadSize = SEARCH_PAGE_SIZE,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { SearchPagingSource(api, query) }
    ).flow

    override fun observeDetail(id: String): Flow<BookDetail?> = bookDao.observeDetail(id).map {
        it?.toDomain()
    }

    override suspend fun refreshDetail(id: String): AppResult<Unit> =
        when (val work = safeApiCall { api.getWork(id) }) {
            // A failed refresh leaves the cached detail untouched.
            is AppResult.Failure -> work
            is AppResult.Success -> {
                // If the author lookup fails, keep the author already cached instead of blanking it.
                val authorName = work.data.firstAuthorId()?.let { fetchAuthorName(it) }
                    ?: bookDao.getDetail(id)?.author
                bookDao.upsertDetail(work.data.toDomain(authorName).toEntity())
                AppResult.Success(Unit)
            }
        }

    private suspend fun fetchAuthorName(authorId: String): String? =
        (safeApiCall { api.getAuthor(authorId).name } as? AppResult.Success)?.data
}

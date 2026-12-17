package com.nicodemus.shelf.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nicodemus.shelf.core.common.AppException
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.common.safeApiCall
import com.nicodemus.shelf.core.data.network.OpenLibraryApi
import com.nicodemus.shelf.core.data.network.toDomain
import com.nicodemus.shelf.core.model.BookSummary

const val SEARCH_PAGE_SIZE = 20
private const val FIRST_PAGE = 1

class SearchPagingSource(
    private val api: OpenLibraryApi,
    private val query: String
) : PagingSource<Int, BookSummary>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, BookSummary> {
        val page = params.key ?: FIRST_PAGE

        return when (
            val result = safeApiCall {
                api.search(
                    query = query,
                    page = page,
                    limit = SEARCH_PAGE_SIZE
                )
            }
        ) {
            is AppResult.Failure -> LoadResult.Error(AppException(result.error))
            is AppResult.Success -> {
                val response = result.data
                val hasMore = response.docs.isNotEmpty() && page * SEARCH_PAGE_SIZE < response.numFound
                LoadResult.Page(
                    data = response.docs.map { it.toDomain() },
                    prevKey = null,
                    nextKey = if (hasMore) page + 1 else null
                )
            }
        }
    }

    override fun getRefreshKey(state: PagingState<Int, BookSummary>): Int? = null
}

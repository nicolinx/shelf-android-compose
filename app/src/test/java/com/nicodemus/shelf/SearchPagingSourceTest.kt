package com.nicodemus.shelf

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.common.AppException
import com.nicodemus.shelf.core.data.network.BookDto
import com.nicodemus.shelf.core.data.network.SearchResponseDto
import com.nicodemus.shelf.core.model.BookSummary
import com.nicodemus.shelf.data.SEARCH_PAGE_SIZE
import com.nicodemus.shelf.data.SearchPagingSource
import com.nicodemus.shelf.testing.FakeOpenLibraryApi
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class SearchPagingSourceTest {
    private val api = FakeOpenLibraryApi()
    private val source = SearchPagingSource(api, "dune")

    private fun refresh(loadSize: Int = SEARCH_PAGE_SIZE) =
        LoadParams.Refresh<Int>(key = null, loadSize = loadSize, placeholdersEnabled = false)

    private fun append(key: Int) =
        LoadParams.Append(key = key, loadSize = SEARCH_PAGE_SIZE, placeholdersEnabled = false)

    private fun docs(count: Int) = List(count) { BookDto(key = "/works/OL${it}W", title = "Book $it") }

    @Test
    fun `first page maps dto to domain and points to page 2`() = runTest {
        api.response = SearchResponseDto(
            numFound = 45,
            docs = listOf(
                BookDto(key = "/works/OL1W", title = "Dune", authorNames = listOf("Frank Herbert"), coverId = 42)
            )
        )

        val page = source.load(refresh()) as LoadResult.Page

        assertThat(page.data).containsExactly(
            BookSummary(id = "OL1W", title = "Dune", author = "Frank Herbert", coverId = 42)
        )
        assertThat(page.prevKey).isNull()
        assertThat(page.nextKey).isEqualTo(2)
    }

    @Test
    fun `last page has no next key`() = runTest {
        api.response = SearchResponseDto(numFound = 45, docs = docs(5))

        val page = source.load(append(key = 3)) as LoadResult.Page

        assertThat(page.nextKey).isNull()
    }

    @Test
    fun `empty result ends paging`() = runTest {
        api.response = SearchResponseDto(numFound = 0, docs = emptyList())

        val page = source.load(refresh()) as LoadResult.Page

        assertThat(page.data).isEmpty()
        assertThat(page.nextKey).isNull()
    }

    @Test
    fun `page size comes from the constant, not from the paging loadSize`() = runTest {
        api.response = SearchResponseDto(numFound = 100, docs = docs(SEARCH_PAGE_SIZE))

        source.load(refresh(loadSize = 60))

        assertThat(api.searchRequests).containsExactly(1 to SEARCH_PAGE_SIZE)
    }

    @Test
    fun `io exception becomes a network app exception`() = runTest {
        api.error = IOException("offline")

        val result = source.load(refresh()) as LoadResult.Error

        assertThat((result.throwable as AppException).error).isEqualTo(AppError.Network)
    }

    @Test
    fun `http exception becomes a server app exception with code`() = runTest {
        api.error = HttpException(Response.error<Any>(503, "".toResponseBody()))

        val result = source.load(refresh()) as LoadResult.Error

        assertThat((result.throwable as AppException).error).isEqualTo(AppError.Server(503))
    }
}

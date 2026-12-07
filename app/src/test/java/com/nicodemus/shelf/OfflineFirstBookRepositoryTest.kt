package com.nicodemus.shelf

import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.data.database.BookDao
import com.nicodemus.shelf.core.data.database.BookEntity
import com.nicodemus.shelf.core.data.network.BookDto
import com.nicodemus.shelf.core.data.network.SearchResponseDto
import com.nicodemus.shelf.core.model.BookSummary
import com.nicodemus.shelf.data.OfflineFirstBookRepository
import com.nicodemus.shelf.testing.FakeOpenLibraryApi
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class OfflineFirstBookRepositoryTest {
    private val api = FakeOpenLibraryApi()
    private val repository = OfflineFirstBookRepository(bookDao = unusedDao(), api = api)

    @Test
    fun `search maps dto to domain`() = runTest {
        api.response = SearchResponseDto(
            docs = listOf(
                BookDto(key = "/works/OL1W", title = "Dune", authorNames = listOf("Frank Herbert"), coverId = 42),
                BookDto(key = "/works/OL2W", title = "Anonymous", authorNames = null, coverId = null)
            )
        )

        val result = repository.search("dune")

        assertThat(result).isEqualTo(
            AppResult.Success(
                listOf(
                    BookSummary(id = "OL1W", title = "Dune", author = "Frank Herbert", coverId = 42),
                    BookSummary(id = "OL2W", title = "Anonymous", author = "Unknown author", coverId = null)
                )
            )
        )
    }

    @Test
    fun `io exception becomes network error`() = runTest {
        api.error = IOException("offline")

        assertThat(repository.search("dune")).isEqualTo(AppResult.Failure(AppError.Network))
    }

    @Test
    fun `http exception becomes server error with code`() = runTest {
        val response = Response.error<Any>(503, "".toResponseBody())
        api.error = HttpException(response)

        assertThat(repository.search("dune")).isEqualTo(AppResult.Failure(AppError.Server(503)))
    }

    private fun unusedDao(): BookDao = object : BookDao {
        override fun observeAll(): Flow<List<BookEntity>> = emptyFlow()

        override suspend fun upsert(book: BookEntity) = Unit

        override suspend fun deleteById(id: String) = Unit
    }
}

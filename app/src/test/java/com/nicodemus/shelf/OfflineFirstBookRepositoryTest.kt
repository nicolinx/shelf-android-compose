package com.nicodemus.shelf

import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.data.database.BookDao
import com.nicodemus.shelf.core.data.database.BookEntity
import com.nicodemus.shelf.core.data.network.AuthorDto
import com.nicodemus.shelf.core.data.network.AuthorKeyDto
import com.nicodemus.shelf.core.data.network.AuthorRoleDto
import com.nicodemus.shelf.core.data.network.BookDto
import com.nicodemus.shelf.core.data.network.SearchResponseDto
import com.nicodemus.shelf.core.data.network.WorkDto
import com.nicodemus.shelf.core.model.BookDetail
import com.nicodemus.shelf.core.model.BookSummary
import com.nicodemus.shelf.data.OfflineFirstBookRepository
import com.nicodemus.shelf.testing.FakeOpenLibraryApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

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

    @Test
    fun `book detail combines work and author name`() = runTest {
        api.work = WorkDto(
            key = "/works/OL1W",
            title = "Dune",
            description = JsonPrimitive("  A desert planet.  "),
            covers = listOf(-1, 42, 43),
            authors = listOf(AuthorRoleDto(AuthorKeyDto("/authors/OL9A")))
        )
        api.author = AuthorDto(name = "Frank Herbert")

        val result = repository.getBookDetail("OL1W")

        assertThat(result).isEqualTo(
            AppResult.Success(
                BookDetail(
                    id = "OL1W",
                    title = "Dune",
                    author = "Frank Herbert",
                    description = "A desert planet.",
                    coverId = 42
                )
            )
        )
    }

    @Test
    fun `book detail reads description sent as an object`() = runTest {
        api.work = WorkDto(
            key = "/works/OL1W",
            title = "Dune",
            description = buildJsonObject {
                put("type", "/type/text")
                put("value", "From an object.")
            }
        )

        val result = repository.getBookDetail("OL1W") as AppResult.Success

        assertThat(result.data.description).isEqualTo("From an object.")
        assertThat(result.data.coverId).isNull()
        assertThat(result.data.author).isEqualTo("Unknown author")
    }

    @Test
    fun `book detail survives a failing author lookup`() = runTest {
        api.work = WorkDto(
            key = "/works/OL1W",
            title = "Dune",
            authors = listOf(AuthorRoleDto(AuthorKeyDto("/authors/OL9A")))
        )
        api.authorError = IOException("offline")

        val result = repository.getBookDetail("OL1W") as AppResult.Success

        assertThat(result.data.author).isEqualTo("Unknown author")
    }

    @Test
    fun `book detail fails when the work cannot be loaded`() = runTest {
        api.error = IOException("offline")

        assertThat(repository.getBookDetail("OL1W")).isEqualTo(AppResult.Failure(AppError.Network))
    }

    private fun unusedDao(): BookDao = object : BookDao {
        override fun observeAll(): Flow<List<BookEntity>> = emptyFlow()

        override fun observeById(id: String): Flow<BookEntity?> = emptyFlow()

        override suspend fun upsert(book: BookEntity) = Unit

        override suspend fun deleteById(id: String) = Unit
    }
}

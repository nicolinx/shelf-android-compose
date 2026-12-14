package com.nicodemus.shelf

import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.common.AppResult
import com.nicodemus.shelf.core.data.database.BookDetailEntity
import com.nicodemus.shelf.core.data.network.AuthorDto
import com.nicodemus.shelf.core.data.network.AuthorKeyDto
import com.nicodemus.shelf.core.data.network.AuthorRoleDto
import com.nicodemus.shelf.core.data.network.BookDto
import com.nicodemus.shelf.core.data.network.SearchResponseDto
import com.nicodemus.shelf.core.data.network.WorkDto
import com.nicodemus.shelf.core.model.BookDetail
import com.nicodemus.shelf.core.model.BookSummary
import com.nicodemus.shelf.data.OfflineFirstBookRepository
import com.nicodemus.shelf.testing.FakeBookDao
import com.nicodemus.shelf.testing.FakeOpenLibraryApi
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class OfflineFirstBookRepositoryTest {
    private val api = FakeOpenLibraryApi()
    private val dao = FakeBookDao()
    private val repository = OfflineFirstBookRepository(bookDao = dao, api = api)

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
    fun `refresh combines work and author name into the cache`() = runTest {
        api.work = WorkDto(
            key = "/works/OL1W",
            title = "Dune",
            description = JsonPrimitive("  A desert planet.  "),
            covers = listOf(-1, 42, 43),
            authors = listOf(AuthorRoleDto(AuthorKeyDto("/authors/OL9A")))
        )
        api.author = AuthorDto(name = "Frank Herbert")

        val result = repository.refreshDetail("OL1W")

        assertThat(result).isEqualTo(AppResult.Success(Unit))
        assertThat(repository.observeDetail("OL1W").first()).isEqualTo(
            BookDetail(
                id = "OL1W",
                title = "Dune",
                author = "Frank Herbert",
                description = "A desert planet.",
                coverId = 42
            )
        )
    }

    @Test
    fun `refresh reads a description sent as an object`() = runTest {
        api.work = WorkDto(
            key = "/works/OL1W",
            title = "Dune",
            description = buildJsonObject {
                put("type", "/type/text")
                put("value", "From an object.")
            }
        )

        repository.refreshDetail("OL1W")

        val cached = repository.observeDetail("OL1W").first()
        assertThat(cached?.description).isEqualTo("From an object.")
        assertThat(cached?.coverId).isNull()
        assertThat(cached?.author).isEqualTo("Unknown author")
    }

    @Test
    fun `refresh survives a failing author lookup`() = runTest {
        api.work = WorkDto(
            key = "/works/OL1W",
            title = "Dune",
            authors = listOf(AuthorRoleDto(AuthorKeyDto("/authors/OL9A")))
        )
        api.authorError = IOException("offline")

        val result = repository.refreshDetail("OL1W")

        assertThat(result).isEqualTo(AppResult.Success(Unit))
        assertThat(repository.observeDetail("OL1W").first()?.author).isEqualTo("Unknown author")
    }

    @Test
    fun `a failing author lookup keeps the author already cached`() = runTest {
        dao.upsertDetail(cachedDune())
        api.work = WorkDto(
            key = "/works/OL1W",
            title = "Dune (new edition)",
            authors = listOf(AuthorRoleDto(AuthorKeyDto("/authors/OL9A")))
        )
        api.authorError = IOException("offline")

        repository.refreshDetail("OL1W")

        val cached = repository.observeDetail("OL1W").first()
        assertThat(cached?.title).isEqualTo("Dune (new edition)")
        assertThat(cached?.author).isEqualTo("Frank Herbert")
    }

    @Test
    fun `a failed refresh leaves the cache untouched`() = runTest {
        dao.upsertDetail(cachedDune())
        api.error = IOException("offline")

        val result = repository.refreshDetail("OL1W")

        assertThat(result).isEqualTo(AppResult.Failure(AppError.Network))
        assertThat(repository.observeDetail("OL1W").first()?.title).isEqualTo("Dune")
    }

    @Test
    fun `nothing is cached before the first refresh`() = runTest {
        assertThat(repository.observeDetail("OL1W").first()).isNull()
    }

    private fun cachedDune() = BookDetailEntity(
        id = "OL1W",
        title = "Dune",
        author = "Frank Herbert",
        description = null,
        coverId = null
    )
}

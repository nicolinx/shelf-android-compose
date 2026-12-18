package com.nicodemus.shelf.core.data.database

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.model.ReadingStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookDaoTest {
    private lateinit var database: ShelfDatabase
    private lateinit var dao: BookDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, ShelfDatabase::class.java).build()
        dao = database.bookDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun observeAllEmitsInsertedBook() = runTest {
        dao.upsert(entity(id = "OL1W", title = "Dune"))

        val books = dao.observeAll().first()

        assertThat(books.map { it.title }).containsExactly("Dune")
    }

    @Test
    fun observeAllOrdersNewestFirst() = runTest {
        dao.upsert(entity(id = "OL1W", title = "Old", addedAt = 1_000))
        dao.upsert(entity(id = "OL2W", title = "New", addedAt = 2_000))

        val titles = dao.observeAll().first().map { it.title }

        assertThat(titles).containsExactly("New", "Old").inOrder()
    }

    @Test
    fun upsertReplacesRowWithSameId() = runTest {
        dao.upsert(entity(id = "OL1W", status = ReadingStatus.WANT_TO_READ))
        dao.upsert(entity(id = "OL1W", status = ReadingStatus.DONE))

        val books = dao.observeAll().first()

        assertThat(books).hasSize(1)
        assertThat(books.single().status).isEqualTo(ReadingStatus.DONE)
    }

    @Test
    fun deleteByIdRemovesBook() = runTest {
        dao.upsert(entity(id = "OL1W"))

        dao.deleteById("OL1W")

        assertThat(dao.observeAll().first()).isEmpty()
    }

    @Test
    fun observeByIdEmitsNullThenTheBook() = runTest {
        assertThat(dao.observeById("OL1W").first()).isNull()

        dao.upsert(entity(id = "OL1W", title = "Dune"))

        assertThat(dao.observeById("OL1W").first()?.title).isEqualTo("Dune")
    }

    @Test
    fun observeDetailEmitsNullThenTheCachedDetail() = runTest {
        assertThat(dao.observeDetail("OL1W").first()).isNull()

        dao.upsertDetail(detail(id = "OL1W", title = "Dune"))

        assertThat(dao.observeDetail("OL1W").first()?.title).isEqualTo("Dune")
    }

    @Test
    fun upsertDetailReplacesTheCachedCopy() = runTest {
        dao.upsertDetail(detail(id = "OL1W", title = "Old"))
        dao.upsertDetail(detail(id = "OL1W", title = "New"))

        assertThat(dao.getDetail("OL1W")?.title).isEqualTo("New")
    }

    @Test
    fun cachedDetailDoesNotTouchTheShelf() = runTest {
        dao.upsertDetail(detail(id = "OL1W"))

        assertThat(dao.observeAll().first()).isEmpty()
    }

    @Test
    fun ratingRoundTripsAndDefaultsToNull() = runTest {
        dao.upsert(entity(id = "OL1W"))
        dao.upsert(entity(id = "OL2W", rating = 4))

        val byId = dao.observeAll().first().associateBy { it.id }

        assertThat(byId.getValue("OL1W").rating).isNull()
        assertThat(byId.getValue("OL2W").rating).isEqualTo(4)
    }

    private fun entity(
        id: String,
        title: String = "Title",
        status: ReadingStatus = ReadingStatus.WANT_TO_READ,
        addedAt: Long = 0L,
        rating: Int? = null
    ) = BookEntity(
        id = id,
        title = title,
        author = "Author",
        coverId = null,
        status = status,
        addedAt = addedAt,
        rating = rating
    )

    private fun detail(id: String, title: String = "Title") = BookDetailEntity(
        id = id,
        title = title,
        author = "Author",
        description = null,
        coverId = null
    )
}

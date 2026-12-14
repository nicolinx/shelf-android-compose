package com.nicodemus.shelf.testing

import com.nicodemus.shelf.core.data.database.BookDao
import com.nicodemus.shelf.core.data.database.BookDetailEntity
import com.nicodemus.shelf.core.data.database.BookEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeBookDao : BookDao {
    private val books = MutableStateFlow<List<BookEntity>>(emptyList())
    private val details = MutableStateFlow<Map<String, BookDetailEntity>>(emptyMap())

    override fun observeAll(): Flow<List<BookEntity>> = books

    override fun observeById(id: String): Flow<BookEntity?> = books.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun upsert(book: BookEntity) {
        books.update { list -> list.filterNot { it.id == book.id } + book }
    }

    override suspend fun deleteById(id: String) {
        books.update { list -> list.filterNot { it.id == id } }
    }

    override fun observeDetail(id: String): Flow<BookDetailEntity?> = details.map { it[id] }

    override suspend fun getDetail(id: String): BookDetailEntity? = details.value[id]

    override suspend fun upsertDetail(detail: BookDetailEntity) {
        details.update { it + (detail.id to detail) }
    }
}

package com.nicodemus.shelf.data

import com.nicodemus.shelf.core.data.database.BookDao
import com.nicodemus.shelf.core.data.database.toDomain
import com.nicodemus.shelf.core.data.database.toEntity
import com.nicodemus.shelf.core.model.Book
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class OfflineFirstBookRepository @Inject constructor(private val bookDao: BookDao) : BookRepository {
    override fun observeShelf(): Flow<List<Book>> =
        bookDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addToShelf(book: Book) {
        bookDao.upsert(book.toEntity())
    }
}

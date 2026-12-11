package com.nicodemus.shelf.core.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :id")
    fun observeById(id: String): Flow<BookEntity?>

    @Upsert
    suspend fun upsert(book: BookEntity)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM book_details WHERE id = :id")
    fun observeDetail(id: String): Flow<BookDetailEntity?>

    @Query("SELECT * FROM book_details WHERE id = :id")
    suspend fun getDetail(id: String): BookDetailEntity?

    @Upsert
    suspend fun upsertDetail(detail: BookDetailEntity)
}

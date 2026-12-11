package com.nicodemus.shelf.core.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book_details")
data class BookDetailEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val description: String?,
    val coverId: Int?
)

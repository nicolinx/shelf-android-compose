package com.nicodemus.shelf.core.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nicodemus.shelf.core.model.ReadingStatus

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val coverId: Int?,
    val status: ReadingStatus,
    val addedAt: Long,
    val rating: Int?
)

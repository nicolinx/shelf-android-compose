package com.nicodemus.shelf.core.data.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [BookEntity::class, BookDetailEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
    exportSchema = true
)
abstract class ShelfDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}

package com.nicodemus.shelf.core.data.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [BookEntity::class, BookDetailEntity::class],
    version = 3,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
    // Schemas are exported to app/schemas/ so migrations can be tested against them.
    exportSchema = true
)
abstract class ShelfDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}

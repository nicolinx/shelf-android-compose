package com.nicodemus.shelf.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [BookEntity::class], version = 1, exportSchema = true)
abstract class ShelfDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}

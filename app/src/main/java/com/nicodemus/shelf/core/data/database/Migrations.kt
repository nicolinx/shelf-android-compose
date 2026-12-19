package com.nicodemus.shelf.core.data.database

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

// Nullable on purpose: books saved before this version have no rating, and
// SQLite fills existing rows with NULL when a column is added.
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE books ADD COLUMN rating INTEGER")
    }
}

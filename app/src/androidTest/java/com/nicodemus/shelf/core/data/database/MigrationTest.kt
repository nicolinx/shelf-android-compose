package com.nicodemus.shelf.core.data.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        ShelfDatabase::class.java
    )

    @Test
    fun migrate2To3_keepsExistingBooksAndLeavesRatingNull() {
        helper.createDatabase(TEST_DB, 2).apply {
            execSQL(
                "INSERT INTO books (id, title, author, coverId, status, addedAt) " +
                        "VALUES ('OL1W', 'Dune', 'Frank Herbert', 42, 'READING', 1000)"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(TEST_DB, 3, true, MIGRATION_2_3)

        migrated.query("SELECT title, status, rating FROM books WHERE id = 'OL1W'").use { cursor ->
            assertThat(cursor.moveToFirst()).isTrue()
            assertThat(cursor.getString(0)).isEqualTo("Dune")
            assertThat(cursor.getString(1)).isEqualTo("READING")
            assertThat(cursor.isNull(2)).isTrue()
        }
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
package com.aetherbyte.kaban.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val TEST_DB = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        KabanDatabase::class.java.name,
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrate1To3() {
        var db = helper.createDatabase(TEST_DB, 1)
        db.execSQL(
            "INSERT INTO categories (id, name, kind, color_argb, icon_key, system_key, is_archived, sort_order, created_at, updated_at) " +
                    "VALUES ('cat_1', 'Food', 'EXPENSE', -1, 'food', NULL, 0, 1, 1000, 1000)"
        )
        db.close()

        db = helper.runMigrationsAndValidate(TEST_DB, 3, true, KabanDatabase.MIGRATION_1_3)

        val cursor = db.query("SELECT sync_pending FROM categories WHERE id = 'cat_1'")
        assertTrue(cursor.moveToFirst())
        assertEquals(1, cursor.getInt(0))
        cursor.close()

        val tableCursor = db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='pending_deletions'")
        assertTrue(tableCursor.moveToFirst())
        tableCursor.close()
    }

    @Test
    fun migrate3To4() {
        var db = helper.createDatabase(TEST_DB, 3)
        db.close()

        db = helper.runMigrationsAndValidate(TEST_DB, 4, true, KabanDatabase.MIGRATION_3_4)
        val tableCursor = db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='journal_entries'")
        assertTrue(tableCursor.moveToFirst())
        tableCursor.close()
    }

    @Test
    fun migrate4To5() {
        var db = helper.createDatabase(TEST_DB, 4)
        db.close()

        db = helper.runMigrationsAndValidate(TEST_DB, 5, true, KabanDatabase.MIGRATION_4_5)
        db.close()
    }

    @Test
    fun migrate5To6() {
        var db = helper.createDatabase(TEST_DB, 5)
        db.close()

        db = helper.runMigrationsAndValidate(TEST_DB, 6, true, KabanDatabase.MIGRATION_5_6)
        db.close()
    }
}

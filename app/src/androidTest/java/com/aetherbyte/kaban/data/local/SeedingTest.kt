package com.aetherbyte.kaban.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock

@RunWith(AndroidJUnit4::class)
class SeedingTest {

    @Test
    fun defaultCategoriesSeededOnceOnCreationAndNotReSeededAfterDeletion() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dbName = "test_seeding.db"
        context.deleteDatabase(dbName)

        val callback = DatabaseCallback(context, Clock.systemDefaultZone())
        var db = Room.databaseBuilder(context, KabanDatabase::class.java, dbName)
            .addCallback(callback)
            .build()

        // 1. Initial creation seeds 14 categories
        val cursor = db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM categories")
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        assertEquals(14, count)

        // 2. Delete all rows
        db.openHelper.writableDatabase.execSQL("DELETE FROM categories")
        val cursorAfterDelete = db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM categories")
        cursorAfterDelete.moveToFirst()
        assertEquals(0, cursorAfterDelete.getInt(0))
        cursorAfterDelete.close()

        // 3. Close database and reopen the same file
        db.close()
        db = Room.databaseBuilder(context, KabanDatabase::class.java, dbName)
            .addCallback(callback)
            .build()

        // 4. Assert count remains 0 (INV-13)
        val cursorReopen = db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM categories")
        cursorReopen.moveToFirst()
        val countReopen = cursorReopen.getInt(0)
        cursorReopen.close()
        assertEquals(0, countReopen)

        db.close()
        context.deleteDatabase(dbName)
    }
}

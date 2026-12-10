package com.aetherbyte.kaban.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseCallback @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clock: Clock
) : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val nowMillis = clock.millis()
        val entities = DefaultCategories.entities(
            resolveName = { resId -> context.getString(resId) },
            nowMillis = nowMillis
        )

        db.beginTransaction()
        try {
            for (entity in entities) {
                val cv = ContentValues().apply {
                    put("id", entity.id)
                    put("name", entity.name)
                    put("kind", entity.kind.name)
                    put("color_argb", entity.colorArgb)
                    put("icon_key", entity.iconKey)
                    put("system_key", entity.systemKey)
                    put("is_archived", if (entity.isArchived) 1 else 0)
                    put("sort_order", entity.sortOrder)
                    put("created_at", entity.createdAt)
                    put("updated_at", entity.updatedAt)
                    put("sync_pending", if (entity.syncPending) 1 else 0)
                }
                db.insert("categories", SQLiteDatabase.CONFLICT_REPLACE, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}

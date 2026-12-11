package com.aetherbyte.kaban.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.aetherbyte.kaban.data.local.dao.BudgetDao
import com.aetherbyte.kaban.data.local.dao.CategoryDao
import com.aetherbyte.kaban.data.local.dao.JournalDao
import com.aetherbyte.kaban.data.local.dao.PendingDeletionDao
import com.aetherbyte.kaban.data.local.dao.SavingsGoalDao
import com.aetherbyte.kaban.data.local.dao.TransactionDao
import com.aetherbyte.kaban.data.local.entity.BudgetEntity
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.data.local.entity.JournalEntryEntity
import com.aetherbyte.kaban.data.local.entity.PendingDeletionEntity
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity

@Database(
    entities = [
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        SavingsGoalEntity::class,
        PendingDeletionEntity::class,
        JournalEntryEntity::class
    ],
    version = 6,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class KabanDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun pendingDeletionDao(): PendingDeletionDao
    abstract fun journalDao(): JournalDao

    companion object {
        val MIGRATION_1_3 = object : Migration(1, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE categories ADD COLUMN sync_pending INTEGER NOT NULL DEFAULT 1")
                database.execSQL("CREATE INDEX IF NOT EXISTS idx_categories_sync ON categories(sync_pending)")

                database.execSQL("ALTER TABLE transactions ADD COLUMN sync_pending INTEGER NOT NULL DEFAULT 1")
                database.execSQL("CREATE INDEX IF NOT EXISTS idx_transactions_sync ON transactions(sync_pending)")

                database.execSQL("ALTER TABLE budgets ADD COLUMN sync_pending INTEGER NOT NULL DEFAULT 1")
                database.execSQL("CREATE INDEX IF NOT EXISTS idx_budgets_sync ON budgets(sync_pending)")

                database.execSQL("ALTER TABLE savings_goals ADD COLUMN sync_pending INTEGER NOT NULL DEFAULT 1")
                database.execSQL("CREATE INDEX IF NOT EXISTS idx_goals_sync ON savings_goals(sync_pending)")

                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS pending_deletions (" +
                            "entity_type TEXT NOT NULL, " +
                            "entity_id TEXT NOT NULL, " +
                            "deleted_at INTEGER NOT NULL, " +
                            "PRIMARY KEY(entity_type, entity_id))"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS journal_entries (" +
                            "id TEXT NOT NULL PRIMARY KEY, " +
                            "title TEXT NOT NULL, " +
                            "body TEXT NOT NULL, " +
                            "entry_date TEXT NOT NULL, " +
                            "linked_goal_id TEXT, " +
                            "linked_transaction_id TEXT, " +
                            "created_at INTEGER NOT NULL, " +
                            "updated_at INTEGER NOT NULL, " +
                            "FOREIGN KEY(linked_goal_id) REFERENCES savings_goals(id) ON DELETE SET NULL, " +
                            "FOREIGN KEY(linked_transaction_id) REFERENCES transactions(id) ON DELETE SET NULL)"
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entries_entry_date ON journal_entries(entry_date)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entries_linked_goal_id ON journal_entries(linked_goal_id)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entries_linked_transaction_id ON journal_entries(linked_transaction_id)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE categories ADD COLUMN icon_color_argb INTEGER")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE savings_goals ADD COLUMN icon_color_argb INTEGER")
            }
        }
    }
}

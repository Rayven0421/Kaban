package com.aetherbyte.kaban.di

import android.content.Context
import androidx.room.Room
import com.aetherbyte.kaban.data.local.DatabaseCallback
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.dao.BudgetDao
import com.aetherbyte.kaban.data.local.dao.CategoryDao
import com.aetherbyte.kaban.data.local.dao.JournalDao
import com.aetherbyte.kaban.data.local.dao.PendingDeletionDao
import com.aetherbyte.kaban.data.local.dao.SavingsGoalDao
import com.aetherbyte.kaban.data.local.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideKabanDatabase(
        @ApplicationContext context: Context,
        callback: DatabaseCallback
    ): KabanDatabase {
        return Room.databaseBuilder(
            context,
            KabanDatabase::class.java,
            "kaban.db"
        )
            .addCallback(callback)
            .addMigrations(
                KabanDatabase.MIGRATION_1_3,
                KabanDatabase.MIGRATION_3_4,
                KabanDatabase.MIGRATION_4_5,
                KabanDatabase.MIGRATION_5_6
            )
            .allowMainThreadQueries()
            .build()
    }

    @Provides
    fun provideCategoryDao(database: KabanDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideSavingsGoalDao(database: KabanDatabase): SavingsGoalDao = database.savingsGoalDao()

    @Provides
    fun provideTransactionDao(database: KabanDatabase): TransactionDao = database.transactionDao()

    @Provides
    fun provideBudgetDao(database: KabanDatabase): BudgetDao = database.budgetDao()

    @Provides
    fun providePendingDeletionDao(database: KabanDatabase): PendingDeletionDao = database.pendingDeletionDao()

    @Provides
    fun provideJournalDao(database: KabanDatabase): JournalDao = database.journalDao()
}

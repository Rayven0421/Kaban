package com.aetherbyte.kaban

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.aetherbyte.kaban.data.local.DatabaseCallback
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.preferences.PreferencesDataSource
import com.aetherbyte.kaban.data.repository.BudgetRepositoryImpl
import com.aetherbyte.kaban.data.repository.CategoryRepositoryImpl
import com.aetherbyte.kaban.data.repository.PreferencesRepositoryImpl
import com.aetherbyte.kaban.data.repository.SavingsRepositoryImpl
import com.aetherbyte.kaban.data.repository.TransactionRepositoryImpl
import com.aetherbyte.kaban.domain.calc.BudgetCalculator
import com.aetherbyte.kaban.domain.calc.GoalCalculator
import com.aetherbyte.kaban.domain.repository.BudgetRepository
import com.aetherbyte.kaban.domain.repository.CategoryRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.SavingsRepository
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import com.aetherbyte.kaban.domain.validation.BudgetValidator
import com.aetherbyte.kaban.domain.validation.CategoryValidator
import com.aetherbyte.kaban.domain.validation.GoalValidator
import com.aetherbyte.kaban.domain.validation.TransactionValidator
import org.junit.rules.ExternalResource
import java.io.File
import java.time.Clock

class TestDatabaseRule(
    val clock: Clock = Clock.systemDefaultZone()
) : ExternalResource() {

    lateinit var database: KabanDatabase
    lateinit var preferencesRepository: PreferencesRepository
    lateinit var categoryRepository: CategoryRepository
    lateinit var transactionRepository: TransactionRepository
    lateinit var budgetRepository: BudgetRepository
    lateinit var savingsRepository: SavingsRepository
    private lateinit var prefsFile: File

    override fun before() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val callback = DatabaseCallback(context, clock)
        database = Room.inMemoryDatabaseBuilder(context, KabanDatabase::class.java)
            .addCallback(callback)
            .allowMainThreadQueries()
            .build()
        database.openHelper.writableDatabase

        prefsFile = File(context.cacheDir, "test_rule_prefs_${System.nanoTime()}.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            produceFile = { prefsFile }
        )
        preferencesRepository = PreferencesRepositoryImpl(PreferencesDataSource(dataStore))

        categoryRepository = CategoryRepositoryImpl(
            database = database,
            categoryDao = database.categoryDao(),
            validator = CategoryValidator(),
            clock = clock
        )

        transactionRepository = TransactionRepositoryImpl(
            database = database,
            transactionDao = database.transactionDao(),
            categoryDao = database.categoryDao(),
            goalDao = database.savingsGoalDao(),
            preferencesRepository = preferencesRepository,
            validator = TransactionValidator(),
            clock = clock
        )

        budgetRepository = BudgetRepositoryImpl(
            database = database,
            budgetDao = database.budgetDao(),
            transactionDao = database.transactionDao(),
            categoryDao = database.categoryDao(),
            preferencesRepository = preferencesRepository,
            validator = BudgetValidator(),
            calculator = BudgetCalculator(),
            clock = clock
        )

        savingsRepository = SavingsRepositoryImpl(
            savingsGoalDao = database.savingsGoalDao(),
            transactionDao = database.transactionDao(),
            preferencesRepository = preferencesRepository,
            validator = GoalValidator(),
            calculator = GoalCalculator(),
            clock = clock
        )
    }

    override fun after() {
        if (::database.isInitialized) {
            database.close()
        }
        if (::prefsFile.isInitialized && prefsFile.exists()) {
            prefsFile.delete()
        }
    }
}

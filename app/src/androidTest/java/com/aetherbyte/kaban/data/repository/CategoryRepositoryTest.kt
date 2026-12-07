package com.aetherbyte.kaban.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.data.local.DatabaseCallback
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.domain.model.CategoryInput
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.validation.CategoryValidator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock

@RunWith(AndroidJUnit4::class)
class CategoryRepositoryTest {

    private lateinit var db: KabanDatabase
    private lateinit var repository: CategoryRepositoryImpl

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val clock = Clock.systemDefaultZone()
        val callback = DatabaseCallback(context, clock)
        db = Room.inMemoryDatabaseBuilder(context, KabanDatabase::class.java)
            .addCallback(callback)
            .allowMainThreadQueries()
            .build()

        // Trigger database creation and seeding by querying
        db.openHelper.writableDatabase

        repository = CategoryRepositoryImpl(
            database = db,
            categoryDao = db.categoryDao(),
            validator = CategoryValidator(),
            clock = clock
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun seeding_contains14Categories() = runBlocking {
        val allCategories = repository.observeAll(includeArchived = true).first()
        assertEquals(14, allCategories.size)
        val expenseCount = allCategories.count { it.kind == CategoryKind.EXPENSE }
        val incomeCount = allCategories.count { it.kind == CategoryKind.INCOME }
        assertEquals(8, expenseCount)
        assertEquals(6, incomeCount)
    }

    @Test
    fun insertDuplicateNameSameKind_rejected() = runBlocking {
        val result = repository.add(
            CategoryInput(
                name = "food & dining",
                kind = CategoryKind.EXPENSE,
                colorArgb = 0,
                iconKey = "food"
            )
        )
        assertTrue(result is AppResult.Failure)
        val failure = result as AppResult.Failure
        assertTrue(failure.error is AppError.Validation)
        val validation = failure.error as AppError.Validation
        assertEquals(ValidationError.NAME_DUPLICATE, validation.issues.first().error)
    }

    @Test
    fun sameNameDifferentKind_allowed() = runBlocking {
        val result = repository.add(
            CategoryInput(
                name = "Food & Dining",
                kind = CategoryKind.INCOME,
                colorArgb = 0,
                iconKey = "food"
            )
        )
        assertTrue(result is AppResult.Success)
    }

    @Test
    fun systemCategoryOperations_protected() = runBlocking {
        val all = repository.observeAll(includeArchived = true).first()
        val systemCat = all.first { it.systemKey != null }

        val updateResult = repository.update(
            systemCat.id,
            CategoryInput(name = "Renamed", kind = systemCat.kind, colorArgb = 0, iconKey = "icon")
        )
        assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_PROTECTED)), updateResult)

        val archiveResult = repository.setArchived(systemCat.id, true)
        assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_PROTECTED)), archiveResult)

        val deleteResult = repository.delete(systemCat.id, null)
        assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_PROTECTED)), deleteResult)
    }

    @Test
    fun lastActiveExpenseCategoryArchive_rejected() = runBlocking {
        val expenseCategories = repository.observeByKind(CategoryKind.EXPENSE, includeArchived = false).first()
        // Archive all except the last one
        for (i in 0 until expenseCategories.size - 1) {
            val res = repository.setArchived(expenseCategories[i].id, true)
            assertTrue(res is AppResult.Success)
        }

        val lastActive = expenseCategories.last()
        val archiveLastResult = repository.setArchived(lastActive.id, true)
        assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.LAST_ACTIVE_CATEGORY)), archiveLastResult)
    }
}

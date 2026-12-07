package com.aetherbyte.kaban.feature.categories

import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.domain.model.CategoryInput
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.CategoryUsage
import com.aetherbyte.kaban.fakes.FakeCategoryRepository
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CategoriesViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val categoryRepo = FakeCategoryRepository()
    private val snackbarController = SnackbarController()

    @Test
    fun testDeleteUnusedCategory() = runTest {
        categoryRepo.add(CategoryInput("Utilities", CategoryKind.EXPENSE, 0, "receipt"))
        val cat = categoryRepo.observeByKind(CategoryKind.EXPENSE).first().first { it.name == "Utilities" }

        val viewModel = CategoriesViewModel(categoryRepo, snackbarController)
        viewModel.onDeleteRequested(cat.id)

        val state = (viewModel.uiState.first { it is UiState.Content } as UiState.Content).data
        assertNotNull(state.deleteRequest)
        assertTrue(state.deleteRequest is DeleteRequest.Simple)

        viewModel.onDeleteConfirmed(cat.id, null)
        val remaining = categoryRepo.observeByKind(CategoryKind.EXPENSE).first()
        assertTrue(remaining.none { it.id == cat.id })
    }

    @Test
    fun testDeleteCategoryInUseRequiresReassign() = runTest {
        categoryRepo.add(CategoryInput("Cat1", CategoryKind.EXPENSE, 0, "receipt"))
        categoryRepo.add(CategoryInput("Cat2", CategoryKind.EXPENSE, 0, "receipt"))

        val cat1 = categoryRepo.observeByKind(CategoryKind.EXPENSE).first().first { it.name == "Cat1" }
        val cat2 = categoryRepo.observeByKind(CategoryKind.EXPENSE).first().first { it.name == "Cat2" }

        categoryRepo.usageMap[cat1.id] = CategoryUsage(transactionCount = 1, budgetCount = 0)

        val viewModel = CategoriesViewModel(categoryRepo, snackbarController)
        viewModel.onDeleteRequested(cat1.id)

        val state = (viewModel.uiState.first { it is UiState.Content } as UiState.Content).data
        assertNotNull(state.deleteRequest)
        assertTrue(state.deleteRequest is DeleteRequest.NeedsReassign)

        viewModel.onDeleteConfirmed(cat1.id, cat2.id)
        val remaining = categoryRepo.observeByKind(CategoryKind.EXPENSE).first()
        assertTrue(remaining.none { it.id == cat1.id })
    }

    @Test
    fun testSelectKind() = runTest {
        categoryRepo.add(CategoryInput("Salary", CategoryKind.INCOME, 0, "wallet"))
        val viewModel = CategoriesViewModel(categoryRepo, snackbarController)
        viewModel.onSelectKind(CategoryKind.INCOME)

        val state = (viewModel.uiState.first { it is UiState.Content } as UiState.Content).data
        assertEquals(CategoryKind.INCOME, state.selectedKind)
    }
}

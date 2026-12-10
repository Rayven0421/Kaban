package com.aetherbyte.kaban.feature.categories.editor

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.domain.model.CategoryInput
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.validation.CategoryValidator
import com.aetherbyte.kaban.fakes.FakeCategoryRepository
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryEditorViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val categoryRepo = FakeCategoryRepository()
    private val validator = CategoryValidator()
    private val snackbarController = SnackbarController()

    @Test
    fun testCreateCategorySuccess() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("kind" to "EXPENSE", "categoryId" to null))
        val viewModel = CategoryEditorViewModel(
            savedStateHandle = savedStateHandle,
            categoryRepository = categoryRepo,
            categoryValidator = validator,
            snackbarController = snackbarController
        )

        viewModel.onNameChange("Entertainment")
        viewModel.events.test {
            viewModel.onSave()
            assertEquals(CategoryEditorEvent.Close, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        val categories = categoryRepo.observeByKind(CategoryKind.EXPENSE).first()
        assertTrue(categories.any { it.name == "Entertainment" })
    }

    @Test
    fun testDuplicateNameFails() = runTest {
        categoryRepo.add(CategoryInput("Food", CategoryKind.EXPENSE, 0, "restaurant"))

        val savedStateHandle = SavedStateHandle(mapOf("kind" to "EXPENSE", "categoryId" to null))
        val viewModel = CategoryEditorViewModel(
            savedStateHandle = savedStateHandle,
            categoryRepository = categoryRepo,
            categoryValidator = validator,
            snackbarController = snackbarController
        )

        viewModel.onNameChange("Food")
        viewModel.onSave()

        val state = viewModel.uiState.value
        assertEquals(ValidationError.NAME_DUPLICATE, state.issue?.error)
    }

    @Test
    fun testEditModeLoadsById() = runTest {
        categoryRepo.add(CategoryInput("Health", CategoryKind.EXPENSE, 123, "health"))
        val cat = categoryRepo.observeByKind(CategoryKind.EXPENSE).first().first { it.name == "Health" }

        val savedStateHandle = SavedStateHandle(mapOf("categoryId" to cat.id, "kind" to null))
        val viewModel = CategoryEditorViewModel(
            savedStateHandle = savedStateHandle,
            categoryRepository = categoryRepo,
            categoryValidator = validator,
            snackbarController = snackbarController
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isEditMode)
        assertEquals("Health", state.name)
    }

    @Test
    fun testEditModeUnknownIdNotFound() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("categoryId" to "non_existent_id", "kind" to null))
        val viewModel = CategoryEditorViewModel(
            savedStateHandle = savedStateHandle,
            categoryRepository = categoryRepo,
            categoryValidator = validator,
            snackbarController = snackbarController
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.notFound)
    }

    @Test
    fun testColorAndIconCustomizationAndSave() = runTest {
        val customColor = 0xFFA78BFA.toInt()
        val customIcon = "shopping_bag"

        val savedStateHandle = SavedStateHandle(mapOf("kind" to "EXPENSE", "categoryId" to null))
        val viewModel = CategoryEditorViewModel(
            savedStateHandle = savedStateHandle,
            categoryRepository = categoryRepo,
            categoryValidator = validator,
            snackbarController = snackbarController
        )

        viewModel.onNameChange("Shopping")
        viewModel.onColorSelect(customColor)
        viewModel.onIconSelect(customIcon)

        val state = viewModel.uiState.value
        assertEquals("Shopping", state.name)
        assertEquals(customColor, state.colorArgb)
        assertEquals(customIcon, state.iconKey)

        viewModel.events.test {
            viewModel.onSave()
            assertEquals(CategoryEditorEvent.Close, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        val categories = categoryRepo.observeByKind(CategoryKind.EXPENSE).first()
        val created = categories.first { it.name == "Shopping" }
        assertEquals(customColor, created.colorArgb)
        assertEquals(customIcon, created.iconKey)
    }

    @Test
    fun testSeparateBackgroundAndIconColors() = runTest {
        val bgColor = 0xFF3A2A80.toInt()
        val iconColor = 0xFF4ADE9A.toInt()

        val savedStateHandle = SavedStateHandle(mapOf("kind" to "EXPENSE", "categoryId" to null))
        val viewModel = CategoryEditorViewModel(
            savedStateHandle = savedStateHandle,
            categoryRepository = categoryRepo,
            categoryValidator = validator,
            snackbarController = snackbarController
        )

        viewModel.onNameChange("Utilities")
        viewModel.onColorSelect(bgColor)
        viewModel.onSeparateColorsToggle(true)
        viewModel.onIconColorSelect(iconColor)

        val state = viewModel.uiState.value
        assertTrue(state.isSeparateColors)
        assertEquals(bgColor, state.colorArgb)
        assertEquals(iconColor, state.iconColorArgb)

        viewModel.events.test {
            viewModel.onSave()
            assertEquals(CategoryEditorEvent.Close, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        val categories = categoryRepo.observeByKind(CategoryKind.EXPENSE).first()
        val created = categories.first { it.name == "Utilities" }
        assertEquals(bgColor, created.colorArgb)
        assertEquals(iconColor, created.iconColorArgb)
    }
}

package com.aetherbyte.kaban.feature.transactions.editor

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.designsystem.components.ColorPalette
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionEditorContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleCategories = listOf(
        Category("1", "Food & Dining", CategoryKind.EXPENSE, ColorPalette.colors[0], "restaurant", null, false, 0, 0L, 0L),
        Category("2", "Transport", CategoryKind.EXPENSE, ColorPalette.colors[1], "directions_bus", null, false, 1, 0L, 0L),
        Category("3", "Shopping", CategoryKind.EXPENSE, ColorPalette.colors[2], "shopping_bag", null, false, 2, 0L, 0L)
    )

    @Test
    fun testInitialCreateState() {
        composeRule.setContent {
            KabanTheme {
                TransactionEditorContent(
                    uiState = TransactionEditorUiState(
                        isEditMode = false,
                        currency = SupportedCurrencies.default
                    ),
                    onTypeChange = {},
                    onAmountChange = {},
                    onCategorySelect = {},
                    onGoalSelect = {},
                    onDateChange = {},
                    onDescriptionChange = {},
                    onNoteChange = {},
                    onSave = {},
                    onDelete = {},
                    onDismissError = {},
                    onCreateGoal = {},
                    onClose = {}
                )
            }
        }

        composeRule.onNodeWithTag("editor_amount").assertIsDisplayed().assertIsFocused()
        composeRule.onNodeWithTag("editor_save").assertIsDisplayed()
        composeRule.onNodeWithTag("editor_save_another").assertIsDisplayed()
        composeRule.onNodeWithTag("editor_delete").assertDoesNotExist()
    }

    @Test
    fun testCategorySelectorDisplaysSelectedCategoryAndOpensBottomSheet() {
        var selectedCatId: String? = null

        composeRule.setContent {
            KabanTheme {
                TransactionEditorContent(
                    uiState = TransactionEditorUiState(
                        isEditMode = false,
                        categories = sampleCategories,
                        currency = SupportedCurrencies.default,
                        form = TransactionFormState(
                            categoryId = "1"
                        )
                    ),
                    onTypeChange = {},
                    onAmountChange = {},
                    onCategorySelect = { selectedCatId = it },
                    onGoalSelect = {},
                    onDateChange = {},
                    onDescriptionChange = {},
                    onNoteChange = {},
                    onSave = {},
                    onDelete = {},
                    onDismissError = {},
                    onCreateGoal = {},
                    onClose = {}
                )
            }
        }

        // Selected category is displayed in compact category selector
        composeRule.onNodeWithTag("category_selector").assertIsDisplayed()
        composeRule.onNodeWithText("Food & Dining").assertIsDisplayed()

        // Click selector opens bottom sheet
        composeRule.onNodeWithTag("category_selector").performClick()

        // Bottom sheet and grid are displayed
        composeRule.onNodeWithTag("category_picker_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("category_picker_grid").assertIsDisplayed()

        // Select Transport category from bottom sheet
        composeRule.onNodeWithTag("category_item_2").performClick()
        assertEquals("2", selectedCatId)
    }

    @Test
    fun testCategoryPickerBottomSheetSearch() {
        composeRule.setContent {
            KabanTheme {
                TransactionEditorContent(
                    uiState = TransactionEditorUiState(
                        isEditMode = false,
                        categories = sampleCategories,
                        currency = SupportedCurrencies.default
                    ),
                    onTypeChange = {},
                    onAmountChange = {},
                    onCategorySelect = {},
                    onGoalSelect = {},
                    onDateChange = {},
                    onDescriptionChange = {},
                    onNoteChange = {},
                    onSave = {},
                    onDelete = {},
                    onDismissError = {},
                    onCreateGoal = {},
                    onClose = {}
                )
            }
        }

        // Open sheet
        composeRule.onNodeWithTag("category_selector").performClick()
        composeRule.onNodeWithTag("category_picker_sheet").assertIsDisplayed()

        // Filter by "Shop"
        composeRule.onNodeWithTag("category_picker_search").performTextInput("Shop")
        composeRule.onNodeWithTag("category_item_3").assertIsDisplayed()
        composeRule.onNodeWithTag("category_item_1").assertDoesNotExist()
    }

    @Test
    fun testAmountInvalidFormatIssueDisplayed() {
        composeRule.setContent {
            KabanTheme {
                TransactionEditorContent(
                    uiState = TransactionEditorUiState(
                        isEditMode = false,
                        currency = SupportedCurrencies.default,
                        form = TransactionFormState(
                            issues = listOf(
                                ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_INVALID_FORMAT)
                            )
                        )
                    ),
                    onTypeChange = {},
                    onAmountChange = {},
                    onCategorySelect = {},
                    onGoalSelect = {},
                    onDateChange = {},
                    onDescriptionChange = {},
                    onNoteChange = {},
                    onSave = {},
                    onDelete = {},
                    onDismissError = {},
                    onCreateGoal = {},
                    onClose = {}
                )
            }
        }

        composeRule.onNodeWithText("Use numbers only, for example 150.50.").assertIsDisplayed()
    }

    @Test
    fun testSavingsSelectedNoGoals() {
        composeRule.setContent {
            KabanTheme {
                TransactionEditorContent(
                    uiState = TransactionEditorUiState(
                        isEditMode = false,
                        currency = SupportedCurrencies.default,
                        goals = emptyList(),
                        form = TransactionFormState(
                            type = TransactionType.SAVINGS_DEPOSIT
                        )
                    ),
                    onTypeChange = {},
                    onAmountChange = {},
                    onCategorySelect = {},
                    onGoalSelect = {},
                    onDateChange = {},
                    onDescriptionChange = {},
                    onNoteChange = {},
                    onSave = {},
                    onDelete = {},
                    onDismissError = {},
                    onCreateGoal = {},
                    onClose = {}
                )
            }
        }

        composeRule.onNodeWithText("Create a savings goal first").assertIsDisplayed()
    }

    @Test
    fun testFontScale20SaveButtonReachable() {
        composeRule.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = currentDensity.density, fontScale = 2.0f)
            ) {
                KabanTheme {
                    TransactionEditorContent(
                        uiState = TransactionEditorUiState(
                            isEditMode = false,
                            currency = SupportedCurrencies.default
                        ),
                        onTypeChange = {},
                        onAmountChange = {},
                        onCategorySelect = {},
                        onGoalSelect = {},
                        onDateChange = {},
                        onDescriptionChange = {},
                        onNoteChange = {},
                        onSave = {},
                        onDelete = {},
                        onDismissError = {},
                        onCreateGoal = {},
                        onClose = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("editor_save").assertExists()
    }
}

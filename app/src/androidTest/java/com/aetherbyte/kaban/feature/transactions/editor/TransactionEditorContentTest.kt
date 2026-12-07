package com.aetherbyte.kaban.feature.transactions.editor

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionEditorContentTest {

    @get:Rule
    val composeRule = createComposeRule()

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

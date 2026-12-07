package com.aetherbyte.kaban.feature.transactions.editor

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.designsystem.adaptive.KabanLayout
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutHeight
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.adaptive.LocalKabanLayoutOverride
import com.aetherbyte.kaban.core.designsystem.components.ColorPalette
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.SavingsGoal
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.LocalDate

private val sampleCategories = listOf(
    Category("1", "Food & Dining", CategoryKind.EXPENSE, ColorPalette.colors[0], "restaurant", null, false, 0, 0L, 0L),
    Category("2", "Transport", CategoryKind.EXPENSE, ColorPalette.colors[1], "directions_bus", null, false, 1, 0L, 0L),
    Category("3", "Shopping", CategoryKind.EXPENSE, ColorPalette.colors[2], "shopping_bag", null, false, 2, 0L, 0L)
)

private val sampleGoals = listOf(
    SavingsGoal("g1", "Emergency Fund", 1000000L, null, null, ColorPalette.colors[3], "savings", false, 0L, 0L)
)

@Preview(name = "Create Mode - Compact", widthDp = 360, heightDp = 800)
@Composable
private fun TransactionEditorCreateCompactPreview() {
    val layout = KabanLayout(LayoutWidth.COMPACT, LayoutHeight.MEDIUM)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.DARK) {
            Surface {
                TransactionEditorContent(
                    uiState = TransactionEditorUiState(
                        isEditMode = false,
                        categories = sampleCategories,
                        goals = sampleGoals,
                        currency = SupportedCurrencies.default,
                        form = TransactionFormState(
                            type = TransactionType.EXPENSE,
                            amountText = "150.00",
                            categoryId = "1",
                            date = LocalDate.of(2026, 11, 20),
                            description = "Lunch"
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
    }
}

@Preview(name = "Edit Mode - Medium", widthDp = 700, heightDp = 900)
@Composable
private fun TransactionEditorEditMediumPreview() {
    val layout = KabanLayout(LayoutWidth.MEDIUM, LayoutHeight.MEDIUM)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.LIGHT) {
            Surface {
                TransactionEditorContent(
                    uiState = TransactionEditorUiState(
                        isEditMode = true,
                        categories = sampleCategories,
                        goals = sampleGoals,
                        currency = SupportedCurrencies.default,
                        form = TransactionFormState(
                            type = TransactionType.EXPENSE,
                            amountText = "1250.50",
                            categoryId = "2",
                            date = LocalDate.of(2026, 11, 15),
                            description = "Train tickets",
                            note = "Business trip to Cebu"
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
    }
}

@Preview(name = "Errors Mode - Expanded", widthDp = 1280, heightDp = 800)
@Composable
private fun TransactionEditorErrorsExpandedPreview() {
    val layout = KabanLayout(LayoutWidth.EXPANDED, LayoutHeight.MEDIUM)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.DARK) {
            Surface {
                TransactionEditorContent(
                    uiState = TransactionEditorUiState(
                        isEditMode = false,
                        categories = sampleCategories,
                        goals = sampleGoals,
                        currency = SupportedCurrencies.default,
                        form = TransactionFormState(
                            type = TransactionType.EXPENSE,
                            amountText = "",
                            issues = listOf(
                                ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_REQUIRED),
                                ValidationIssue(ValidationField.CATEGORY, ValidationError.CATEGORY_REQUIRED)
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
    }
}

@Preview(name = "Savings No Goals - Landscape", widthDp = 800, heightDp = 360)
@Composable
private fun TransactionEditorSavingsNoGoalsLandscapePreview() {
    val layout = KabanLayout(LayoutWidth.MEDIUM, LayoutHeight.COMPACT)
    CompositionLocalProvider(LocalKabanLayoutOverride provides layout) {
        KabanTheme(themeMode = ThemeMode.DARK) {
            Surface {
                TransactionEditorContent(
                    uiState = TransactionEditorUiState(
                        isEditMode = false,
                        categories = sampleCategories,
                        goals = emptyList(),
                        currency = SupportedCurrencies.default,
                        form = TransactionFormState(
                            type = TransactionType.SAVINGS_DEPOSIT,
                            amountText = "5000.00"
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
    }
}

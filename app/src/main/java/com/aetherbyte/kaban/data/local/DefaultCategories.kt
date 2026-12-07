package com.aetherbyte.kaban.data.local

import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.domain.model.CategoryKind

data class DefaultCategoryRow(
    val id: String,
    val nameResId: Int,
    val kind: CategoryKind,
    val colorArgb: Int,
    val iconKey: String,
    val systemKey: String?,
    val sortOrder: Int
)

object DefaultCategories {

    val rows = listOf(
        DefaultCategoryRow("cat_expense_food", R.string.category_default_food, CategoryKind.EXPENSE, 0xFFE69F00.toInt(), "restaurant", null, 0),
        DefaultCategoryRow("cat_expense_transport", R.string.category_default_transport, CategoryKind.EXPENSE, 0xFF56B4E9.toInt(), "directions_bus", null, 1),
        DefaultCategoryRow("cat_expense_bills", R.string.category_default_bills, CategoryKind.EXPENSE, 0xFF0072B2.toInt(), "receipt", null, 2),
        DefaultCategoryRow("cat_expense_shopping", R.string.category_default_shopping, CategoryKind.EXPENSE, 0xFFCC79A7.toInt(), "shopping_bag", null, 3),
        DefaultCategoryRow("cat_expense_health", R.string.category_default_health, CategoryKind.EXPENSE, 0xFF009E73.toInt(), "health", null, 4),
        DefaultCategoryRow("cat_expense_entertainment", R.string.category_default_entertainment, CategoryKind.EXPENSE, 0xFF8E7CC3.toInt(), "movie", null, 5),
        DefaultCategoryRow("cat_expense_education", R.string.category_default_education, CategoryKind.EXPENSE, (0xD55E00.toInt() or 0xFF000000.toInt()), "school", null, 6),
        DefaultCategoryRow("cat_expense_other", R.string.category_default_other_expense, CategoryKind.EXPENSE, 0xFF999999.toInt(), "category", null, 7),
        DefaultCategoryRow("cat_income_salary", R.string.category_default_salary, CategoryKind.INCOME, 0xFF009E73.toInt(), "work", null, 0),
        DefaultCategoryRow("cat_income_allowance", R.string.category_default_allowance, CategoryKind.INCOME, 0xFF56B4E9.toInt(), "wallet", null, 1),
        DefaultCategoryRow("cat_income_business", R.string.category_default_business, CategoryKind.INCOME, 0xFFE69F00.toInt(), "store", null, 2),
        DefaultCategoryRow("cat_income_gifts", R.string.category_default_gifts, CategoryKind.INCOME, 0xFFCC79A7.toInt(), "card_giftcard", null, 3),
        DefaultCategoryRow("cat_income_other", R.string.category_default_other_income, CategoryKind.INCOME, 0xFF999999.toInt(), "category", null, 4),
        DefaultCategoryRow("cat_income_opening", R.string.category_default_opening_balance, CategoryKind.INCOME, 0xFF4DB6AC.toInt(), "account_balance", "OPENING_BALANCE", 5)
    )

    fun entities(resolveName: (Int) -> String, nowMillis: Long): List<CategoryEntity> {
        return rows.map { row ->
            CategoryEntity(
                id = row.id,
                name = resolveName(row.nameResId),
                kind = row.kind,
                colorArgb = row.colorArgb,
                iconKey = row.iconKey,
                systemKey = row.systemKey,
                isArchived = false,
                sortOrder = row.sortOrder,
                createdAt = nowMillis,
                updatedAt = nowMillis
            )
        }
    }
}

package com.aetherbyte.kaban.navigation

import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TopLevelDestinationTest {

    @Test
    fun testFromRouteClassMapping() {
        assertEquals(TopLevelDestination.HOME, TopLevelDestination.fromRouteClass(Route.Dashboard::class))
        assertEquals(TopLevelDestination.TRANSACTIONS, TopLevelDestination.fromRouteClass(Route.Transactions::class))
        assertEquals(TopLevelDestination.BUDGETS, TopLevelDestination.fromRouteClass(Route.Budgets::class))
        assertEquals(TopLevelDestination.SAVINGS, TopLevelDestination.fromRouteClass(Route.Savings::class))
        assertEquals(TopLevelDestination.SAVINGS, TopLevelDestination.fromRouteClass(Route.GoalDetail::class))
        assertEquals(TopLevelDestination.MORE, TopLevelDestination.fromRouteClass(Route.More::class))
        assertEquals(TopLevelDestination.MORE, TopLevelDestination.fromRouteClass(Route.Reports::class))
        assertEquals(TopLevelDestination.MORE, TopLevelDestination.fromRouteClass(Route.Categories::class))
        assertEquals(TopLevelDestination.MORE, TopLevelDestination.fromRouteClass(Route.BackupRestore::class))
        assertEquals(TopLevelDestination.MORE, TopLevelDestination.fromRouteClass(Route.Settings::class))
        assertEquals(TopLevelDestination.MORE, TopLevelDestination.fromRouteClass(Route.About::class))

        // Editors return null (keep current tab)
        assertNull(TopLevelDestination.fromRouteClass(Route.TransactionEditor::class))
        assertNull(TopLevelDestination.fromRouteClass(Route.BudgetEditor::class))
        assertNull(TopLevelDestination.fromRouteClass(Route.GoalEditor::class))
        assertNull(TopLevelDestination.fromRouteClass(Route.CategoryEditor::class))
    }

    @Test
    fun testRouteEnumHelpers() {
        val txValid = Route.Transactions(initialType = "INCOME")
        assertEquals(TransactionType.INCOME, txValid.initialTypeOrNull())

        val txInvalid = Route.Transactions(initialType = "INVALID")
        assertNull(txInvalid.initialTypeOrNull())

        val txNull = Route.Transactions(initialType = null)
        assertNull(txNull.initialTypeOrNull())

        val editorValid = Route.TransactionEditor(type = "EXPENSE")
        assertEquals(TransactionType.EXPENSE, editorValid.typeOrNull())

        val editorInvalid = Route.TransactionEditor(type = "UNKNOWN")
        assertNull(editorInvalid.typeOrNull())

        val categoryValid = Route.CategoryEditor(kind = "INCOME")
        assertEquals(CategoryKind.INCOME, categoryValid.kindOrNull())

        val categoryInvalid = Route.CategoryEditor(kind = "INVALID")
        assertNull(categoryInvalid.kindOrNull())
    }
}

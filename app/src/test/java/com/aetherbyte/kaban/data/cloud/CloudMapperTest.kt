package com.aetherbyte.kaban.data.cloud

import com.aetherbyte.kaban.data.local.entity.BudgetEntity
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CloudMapperTest {

    @Test
    fun testCategoryRoundTrip() {
        val entity = CategoryEntity(
            id = "cat_1",
            name = "Groceries",
            kind = CategoryKind.EXPENSE,
            colorArgb = 12345,
            iconKey = "cart",
            systemKey = null,
            isArchived = false,
            sortOrder = 1,
            createdAt = 1000L,
            updatedAt = 2000L
        )
        val map = CloudMapper.categoryToMap(entity)
        val mapped = CloudMapper.mapToCategory("cat_1", map)
        assertEquals(entity.id, mapped.id)
        assertEquals(entity.name, mapped.name)
        assertEquals(entity.kind, mapped.kind)
        assertEquals(entity.colorArgb, mapped.colorArgb)
        assertEquals(entity.updatedAt, mapped.updatedAt)
    }

    @Test
    fun testNumericTolerance() {
        val map: Map<String, Any?> = mapOf(
            "name" to "Test",
            "kind" to "EXPENSE",
            "colorArgb" to 123.0, // Double instead of Int/Long
            "sortOrder" to 5,
            "createdAt" to 1000L,
            "updatedAt" to 2000L
        )
        val category = CloudMapper.mapToCategory("c1", map)
        assertEquals(123, category.colorArgb)
        assertEquals(5, category.sortOrder)
    }

    @Test
    fun testTombstoneShape() {
        val tombstone = CloudMapper.tombstoneToMap(5000L)
        assertEquals(5000L, tombstone["deletedAt"])
        assertEquals(5000L, tombstone["updatedAt"])
        assertEquals(2, tombstone.size)
    }
}

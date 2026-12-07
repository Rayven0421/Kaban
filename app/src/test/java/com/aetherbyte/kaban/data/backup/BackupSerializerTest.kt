package com.aetherbyte.kaban.data.backup

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.fakes.TestFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class BackupSerializerTest {

    @Test
    fun roundTrip_fixtureData_encodesAndDecodesIdentically() {
        val originalDoc = BackupDocument(
            backupSchemaVersion = 1,
            appVersionName = "1.0.0",
            createdAtEpochMs = 1700000000000L,
            currencyCode = TestFixtures.FX_CURRENCY,
            categories = TestFixtures.defaultCategories.map { cat ->
                BackupCategory(
                    id = cat.id,
                    name = cat.name,
                    kind = cat.kind.name,
                    colorArgb = cat.colorArgb,
                    iconKey = cat.iconKey,
                    systemKey = cat.systemKey,
                    isArchived = cat.isArchived,
                    sortOrder = cat.sortOrder,
                    createdAt = cat.createdAt,
                    updatedAt = cat.updatedAt
                )
            },
            transactions = TestFixtures.fixtureTransactions.map { tx ->
                BackupTransaction(
                    id = tx.id,
                    type = tx.type.name,
                    amountMinor = tx.amountMinor,
                    occurredOn = tx.occurredOn.toString(),
                    categoryId = tx.categoryId,
                    goalId = tx.goalId,
                    description = tx.description,
                    note = tx.note,
                    createdAt = tx.createdAt,
                    updatedAt = tx.updatedAt
                )
            },
            budgets = TestFixtures.budgets.map { b ->
                BackupBudget(
                    id = b.id,
                    periodType = b.periodType.name,
                    categoryId = b.categoryId,
                    amountMinor = b.amountMinor,
                    startDate = b.startDate.toString(),
                    endDate = b.endDate?.toString() ?: "",
                    createdAt = b.createdAt,
                    updatedAt = b.updatedAt
                )
            },
            savingsGoals = TestFixtures.goals.map { g ->
                BackupSavingsGoal(
                    id = g.id,
                    name = g.name,
                    targetAmountMinor = g.targetAmountMinor,
                    targetDate = g.targetDate?.toString(),
                    description = g.description,
                    colorArgb = g.colorArgb,
                    iconKey = g.iconKey,
                    isArchived = g.isArchived,
                    createdAt = g.createdAt,
                    updatedAt = g.updatedAt
                )
            }
        )

        val out = ByteArrayOutputStream()
        BackupSerializer.encode(originalDoc, out)

        val input = ByteArrayInputStream(out.toByteArray())
        val result = BackupSerializer.decode(input)

        assertTrue(result is AppResult.Success)
        val decodedDoc = (result as AppResult.Success).value
        assertEquals(originalDoc, decodedDoc)
    }

    @Test
    fun decode_malformedJson_returnsBackupInvalid() {
        val malformedJson = "{ \"backupSchemaVersion\": 1, \"appVersionName\": "
        val input = ByteArrayInputStream(malformedJson.toByteArray())
        val result = BackupSerializer.decode(input)

        assertTrue(result is AppResult.Failure)
        val failure = result as AppResult.Failure
        assertEquals(AppError.Conflict(ConflictReason.BACKUP_INVALID), failure.error)
    }

    @Test
    fun decode_emptyInput_returnsBackupInvalid() {
        val input = ByteArrayInputStream("".toByteArray())
        val result = BackupSerializer.decode(input)

        assertTrue(result is AppResult.Failure)
        val failure = result as AppResult.Failure
        assertEquals(AppError.Conflict(ConflictReason.BACKUP_INVALID), failure.error)
    }

    @Test
    fun decode_missingRequiredFields_returnsBackupInvalid() {
        val json = """
            {
                "backupSchemaVersion": 1,
                "createdAtEpochMs": 1700000000000
            }
        """.trimIndent()
        val input = ByteArrayInputStream(json.toByteArray())
        val result = BackupSerializer.decode(input)

        assertTrue(result is AppResult.Failure)
        val failure = result as AppResult.Failure
        assertEquals(AppError.Conflict(ConflictReason.BACKUP_INVALID), failure.error)
    }

    @Test
    fun decode_unknownExtraFields_ignoresUnknownFieldsAndSucceeds() {
        val json = """
            {
                "backupSchemaVersion": 1,
                "appVersionName": "1.0.0",
                "createdAtEpochMs": 1700000000000,
                "currencyCode": "PHP",
                "unknownField": "some_value",
                "extraObject": { "nested": 123 },
                "categories": []
            }
        """.trimIndent()
        val input = ByteArrayInputStream(json.toByteArray())
        val result = BackupSerializer.decode(input)

        assertTrue(result is AppResult.Success)
        val doc = (result as AppResult.Success).value
        assertEquals(1, doc.backupSchemaVersion)
        assertEquals("1.0.0", doc.appVersionName)
        assertEquals("PHP", doc.currencyCode)
        assertTrue(doc.categories.isEmpty())
    }
}

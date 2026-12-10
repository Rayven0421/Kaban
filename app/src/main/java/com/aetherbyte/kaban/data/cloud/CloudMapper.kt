package com.aetherbyte.kaban.data.cloud

import com.aetherbyte.kaban.data.local.entity.BudgetEntity
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.TransactionType
import java.time.LocalDate

object CloudMapper {

    private fun Any?.toLongValue(): Long = when (this) {
        is Long -> this
        is Int -> this.toLong()
        is Double -> this.toLong()
        is Number -> this.toLong()
        else -> 0L
    }

    private fun Any?.toIntValue(): Int = when (this) {
        is Int -> this
        is Long -> this.toInt()
        is Double -> this.toInt()
        is Number -> this.toInt()
        else -> 0
    }

    private fun Any?.toBooleanValue(): Boolean = when (this) {
        is Boolean -> this
        else -> false
    }

    // Category
    fun categoryToMap(entity: CategoryEntity): Map<String, Any?> = mapOf(
        "id" to entity.id,
        "name" to entity.name,
        "kind" to entity.kind.name,
        "colorArgb" to entity.colorArgb,
        "iconKey" to entity.iconKey,
        "systemKey" to entity.systemKey,
        "isArchived" to entity.isArchived,
        "sortOrder" to entity.sortOrder,
        "createdAt" to entity.createdAt,
        "updatedAt" to entity.updatedAt,
        "deletedAt" to null
    )

    fun mapToCategory(id: String, map: Map<String, Any?>, syncPending: Boolean = false): CategoryEntity {
        return CategoryEntity(
            id = id,
            name = (map["name"] as? String) ?: "",
            kind = CategoryKind.valueOf((map["kind"] as? String) ?: CategoryKind.EXPENSE.name),
            colorArgb = map["colorArgb"].toIntValue(),
            iconKey = (map["iconKey"] as? String) ?: "",
            systemKey = map["systemKey"] as? String,
            isArchived = map["isArchived"].toBooleanValue(),
            sortOrder = map["sortOrder"].toIntValue(),
            createdAt = map["createdAt"].toLongValue(),
            updatedAt = map["updatedAt"].toLongValue(),
            syncPending = syncPending
        )
    }

    // SavingsGoal
    fun goalToMap(entity: SavingsGoalEntity): Map<String, Any?> = mapOf(
        "id" to entity.id,
        "name" to entity.name,
        "targetAmountMinor" to entity.targetAmountMinor,
        "targetDate" to entity.targetDate?.toString(),
        "description" to entity.description,
        "colorArgb" to entity.colorArgb,
        "iconKey" to entity.iconKey,
        "isArchived" to entity.isArchived,
        "createdAt" to entity.createdAt,
        "updatedAt" to entity.updatedAt,
        "deletedAt" to null
    )

    fun mapToGoal(id: String, map: Map<String, Any?>, syncPending: Boolean = false): SavingsGoalEntity {
        val targetDateStr = map["targetDate"] as? String
        return SavingsGoalEntity(
            id = id,
            name = (map["name"] as? String) ?: "",
            targetAmountMinor = map["targetAmountMinor"].toLongValue(),
            targetDate = targetDateStr?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) },
            description = map["description"] as? String,
            colorArgb = map["colorArgb"].toIntValue(),
            iconKey = (map["iconKey"] as? String) ?: "",
            isArchived = map["isArchived"].toBooleanValue(),
            createdAt = map["createdAt"].toLongValue(),
            updatedAt = map["updatedAt"].toLongValue(),
            syncPending = syncPending
        )
    }

    // Budget
    fun budgetToMap(entity: BudgetEntity): Map<String, Any?> = mapOf(
        "id" to entity.id,
        "periodType" to entity.periodType.name,
        "categoryId" to entity.categoryId,
        "amountMinor" to entity.amountMinor,
        "startDate" to entity.startDate.toString(),
        "endDate" to entity.endDate?.toString(),
        "createdAt" to entity.createdAt,
        "updatedAt" to entity.updatedAt,
        "deletedAt" to null
    )

    fun mapToBudget(id: String, map: Map<String, Any?>, syncPending: Boolean = false): BudgetEntity {
        val startDateStr = (map["startDate"] as? String) ?: "2026-01-01"
        val endDateStr = map["endDate"] as? String
        return BudgetEntity(
            id = id,
            periodType = BudgetPeriodType.valueOf((map["periodType"] as? String) ?: BudgetPeriodType.MONTHLY.name),
            categoryId = map["categoryId"] as? String,
            amountMinor = map["amountMinor"].toLongValue(),
            startDate = LocalDate.parse(startDateStr),
            endDate = endDateStr?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) },
            createdAt = map["createdAt"].toLongValue(),
            updatedAt = map["updatedAt"].toLongValue(),
            syncPending = syncPending
        )
    }

    // Transaction
    fun transactionToMap(entity: TransactionEntity): Map<String, Any?> = mapOf(
        "id" to entity.id,
        "type" to entity.type.name,
        "amountMinor" to entity.amountMinor,
        "occurredOn" to entity.occurredOn.toString(),
        "categoryId" to entity.categoryId,
        "goalId" to entity.goalId,
        "description" to entity.description,
        "note" to entity.note,
        "createdAt" to entity.createdAt,
        "updatedAt" to entity.updatedAt,
        "deletedAt" to null
    )

    fun mapToTransaction(id: String, map: Map<String, Any?>, syncPending: Boolean = false): TransactionEntity {
        val occurredOnStr = (map["occurredOn"] as? String) ?: "2026-01-01"
        return TransactionEntity(
            id = id,
            type = TransactionType.valueOf((map["type"] as? String) ?: TransactionType.EXPENSE.name),
            amountMinor = map["amountMinor"].toLongValue(),
            occurredOn = LocalDate.parse(occurredOnStr),
            categoryId = map["categoryId"] as? String,
            goalId = map["goalId"] as? String,
            description = (map["description"] as? String) ?: "",
            note = map["note"] as? String,
            createdAt = map["createdAt"].toLongValue(),
            updatedAt = map["updatedAt"].toLongValue(),
            syncPending = syncPending
        )
    }

    // Tombstone
    fun tombstoneToMap(deletedAt: Long): Map<String, Any?> = mapOf(
        "deletedAt" to deletedAt,
        "updatedAt" to deletedAt
    )

    // Profile
    fun profileToMap(profile: CloudProfile): Map<String, Any?> = mapOf(
        "currencyCode" to profile.currencyCode,
        "displayName" to profile.displayName,
        "updatedAt" to profile.updatedAt
    )

    fun mapToProfile(map: Map<String, Any?>): CloudProfile {
        return CloudProfile(
            currencyCode = (map["currencyCode"] as? String) ?: "USD",
            displayName = map["displayName"] as? String,
            updatedAt = map["updatedAt"].toLongValue()
        )
    }
}

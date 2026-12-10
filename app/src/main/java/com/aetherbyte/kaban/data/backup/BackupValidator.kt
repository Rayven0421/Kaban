package com.aetherbyte.kaban.data.backup

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.ImportMode
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.validation.ValidationLimits
import java.time.LocalDate
import java.time.format.DateTimeParseException
import javax.inject.Inject

class BackupValidator @Inject constructor() {

    fun validate(
        document: BackupDocument,
        today: LocalDate,
        mode: ImportMode,
        localCurrencyCode: String,
        existingCategoryIds: Set<String> = emptySet(),
        existingGoalIds: Set<String> = emptySet()
    ): AppResult<Unit> {
        if (document.backupSchemaVersion > 2) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_UNSUPPORTED_VERSION))
        }
        if (document.backupSchemaVersion <= 0) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
        }

        if (document.journalEntries.map { it.id }.distinct().size != document.journalEntries.size) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
        }
        for (j in document.journalEntries) {
            if (j.title.isBlank() || j.title.length > ValidationLimits.JOURNAL_TITLE_MAX) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
            if (j.body.length > ValidationLimits.JOURNAL_BODY_MAX) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
            try {
                LocalDate.parse(j.entryDate)
            } catch (_: DateTimeParseException) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
        }

        if (mode == ImportMode.MERGE && document.currencyCode != localCurrencyCode) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
        }

        val currency = SupportedCurrencies.byCode(document.currencyCode)
        val maxAmount = ValidationLimits.maxAmountMinor(currency)

        if (document.categories.map { it.id }.distinct().size != document.categories.size) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
        }
        if (document.transactions.map { it.id }.distinct().size != document.transactions.size) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
        }
        if (document.budgets.map { it.id }.distinct().size != document.budgets.size) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
        }
        if (document.savingsGoals.map { it.id }.distinct().size != document.savingsGoals.size) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
        }

        val fileCategoriesById = document.categories.associateBy { it.id }
        var openingBalanceCount = 0
        for (cat in document.categories) {
            if (cat.name.isBlank() || cat.name.length > ValidationLimits.CATEGORY_NAME_MAX) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
            if (cat.kind != CategoryKind.EXPENSE.name && cat.kind != CategoryKind.INCOME.name) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
            if (cat.systemKey == "OPENING_BALANCE") {
                openingBalanceCount++
            }
        }
        if (openingBalanceCount > 1) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
        }

        for (goal in document.savingsGoals) {
            if (goal.name.isBlank() || goal.name.length > ValidationLimits.GOAL_NAME_MAX) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
            if (goal.targetAmountMinor != null && (goal.targetAmountMinor <= 0 || goal.targetAmountMinor > maxAmount)) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
            if (goal.targetDate != null) {
                try {
                    LocalDate.parse(goal.targetDate)
                } catch (_: DateTimeParseException) {
                    return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                }
            }
            if (goal.description != null && goal.description.length > ValidationLimits.GOAL_DESCRIPTION_MAX) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
        }

        val goalNetSaved = mutableMapOf<String, Long>()
        for (tx in document.transactions) {
            val goalId = tx.goalId
            if (goalId != null) {
                val current = goalNetSaved.getOrDefault(goalId, 0L)
                if (tx.type == TransactionType.SAVINGS_DEPOSIT.name) {
                    goalNetSaved[goalId] = current + tx.amountMinor
                } else if (tx.type == TransactionType.SAVINGS_WITHDRAWAL.name) {
                    goalNetSaved[goalId] = current - tx.amountMinor
                }
            }
        }
        if (goalNetSaved.values.any { it < 0 }) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
        }

        for (tx in document.transactions) {
            if (tx.amountMinor <= 0 || tx.amountMinor > maxAmount) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }

            val date = try {
                LocalDate.parse(tx.occurredOn)
            } catch (_: DateTimeParseException) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }

            if (date.isAfter(today)) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }

            if (tx.description != null && tx.description.length > ValidationLimits.DESCRIPTION_MAX) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
            if (tx.note != null && tx.note.length > ValidationLimits.NOTE_MAX) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }

            when (tx.type) {
                TransactionType.EXPENSE.name, TransactionType.INCOME.name -> {
                    if (tx.categoryId == null || tx.goalId != null) {
                        return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                    }
                    val cat = fileCategoriesById[tx.categoryId]
                    if (cat != null) {
                        if (tx.type == TransactionType.EXPENSE.name && cat.kind != CategoryKind.EXPENSE.name) {
                            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                        }
                        if (tx.type == TransactionType.INCOME.name && cat.kind != CategoryKind.INCOME.name) {
                            return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                        }
                    } else if (mode != ImportMode.MERGE || !existingCategoryIds.contains(tx.categoryId)) {
                        return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                    }
                }

                TransactionType.SAVINGS_DEPOSIT.name, TransactionType.SAVINGS_WITHDRAWAL.name -> {
                    if (tx.goalId == null || tx.categoryId != null) {
                        return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                    }
                    val hasGoal = document.savingsGoals.any { it.id == tx.goalId } ||
                        (mode == ImportMode.MERGE && existingGoalIds.contains(tx.goalId))
                    if (!hasGoal) {
                        return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                    }
                }

                else -> return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
        }

        for (b in document.budgets) {
            if (b.amountMinor <= 0 || b.amountMinor > maxAmount) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }

            val startDate = try {
                LocalDate.parse(b.startDate)
            } catch (_: DateTimeParseException) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }

            val endDate = if (b.endDate.isNotBlank()) {
                try {
                    LocalDate.parse(b.endDate)
                } catch (_: DateTimeParseException) {
                    return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                }
            } else null

            when (b.periodType) {
                BudgetPeriodType.MONTHLY.name -> {
                    if (endDate != null && endDate.isBefore(startDate)) {
                        return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                    }
                }
                BudgetPeriodType.CUSTOM.name -> {
                    if (endDate == null || endDate.isBefore(startDate)) {
                        return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                    }
                }
                else -> return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }

            if (b.categoryId != null) {
                val cat = fileCategoriesById[b.categoryId]
                if (cat != null) {
                    if (cat.kind != CategoryKind.EXPENSE.name) {
                        return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                    }
                } else if (mode != ImportMode.MERGE || !existingCategoryIds.contains(b.categoryId)) {
                    return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
                }
            }
        }

        return AppResult.Success(Unit)
    }
}

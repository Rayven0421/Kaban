package com.aetherbyte.kaban.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.aetherbyte.kaban.BuildConfig
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.IoDispatcher
import com.aetherbyte.kaban.core.common.safeCall
import com.aetherbyte.kaban.data.backup.BackupBudget
import com.aetherbyte.kaban.data.backup.BackupCategory
import com.aetherbyte.kaban.data.backup.BackupDocument
import com.aetherbyte.kaban.data.backup.BackupJournalEntry
import com.aetherbyte.kaban.data.backup.BackupSavingsGoal
import com.aetherbyte.kaban.data.backup.BackupSerializer
import com.aetherbyte.kaban.data.backup.BackupTransaction
import com.aetherbyte.kaban.data.backup.BackupValidator
import com.aetherbyte.kaban.data.local.DefaultCategories
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.dao.BudgetDao
import com.aetherbyte.kaban.data.local.dao.CategoryDao
import com.aetherbyte.kaban.data.local.dao.JournalDao
import com.aetherbyte.kaban.data.local.dao.SavingsGoalDao
import com.aetherbyte.kaban.data.local.dao.TransactionDao
import com.aetherbyte.kaban.data.local.entity.BudgetEntity
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.data.local.entity.JournalEntryEntity
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.ImportMode
import com.aetherbyte.kaban.domain.model.ImportSummary
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.repository.DataManagementRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class DataManagementRepositoryImpl @Inject constructor(
    private val database: KabanDatabase,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val goalDao: SavingsGoalDao,
    private val journalDao: JournalDao,
    private val validator: BackupValidator,
    private val preferencesRepository: PreferencesRepository,
    private val authRepository: com.aetherbyte.kaban.domain.repository.AuthRepository,
    private val clock: Clock,
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : DataManagementRepository {

    override suspend fun exportBackup(out: OutputStream): AppResult<Unit> = withContext(ioDispatcher) {
        safeCall {
            val categories = categoryDao.getAll().map { cat ->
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
            }
            val transactions = transactionDao.getAll().map { tx ->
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
            }
            val budgets = budgetDao.getAll().map { b ->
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
            }
            val goals = goalDao.getAll().map { g ->
                BackupSavingsGoal(
                    id = g.id,
                    name = g.name,
                    targetAmountMinor = g.targetAmountMinor,
                    targetDate = g.targetDate?.toString(),
                    description = g.description,
                    colorArgb = g.colorArgb,
                    iconColorArgb = g.iconColorArgb,
                    iconKey = g.iconKey,
                    isArchived = g.isArchived,
                    createdAt = g.createdAt,
                    updatedAt = g.updatedAt
                )
            }
            val journalEntries = journalDao.getAllList().map { j ->
                BackupJournalEntry(
                    id = j.id,
                    title = j.title,
                    body = j.body,
                    entryDate = j.entryDate,
                    linkedGoalId = j.linkedGoalId,
                    linkedTransactionId = j.linkedTransactionId,
                    createdAt = j.createdAt,
                    updatedAt = j.updatedAt
                )
            }

            val currencyCode = preferencesRepository.preferences.first().currencyCode
            val nowMs = clock.instant().toEpochMilli()
            val doc = BackupDocument(
                backupSchemaVersion = 2,
                appVersionName = BuildConfig.VERSION_NAME,
                createdAtEpochMs = nowMs,
                currencyCode = currencyCode,
                categories = categories,
                transactions = transactions,
                budgets = budgets,
                savingsGoals = goals,
                journalEntries = journalEntries
            )

            BackupSerializer.encode(doc, out)
            val result = preferencesRepository.setLastBackupAt(nowMs)
            if (result is AppResult.Failure) {
                throw IllegalStateException("Failed to update last backup time")
            }
        }
    }

    override suspend fun importBackup(input: InputStream, mode: ImportMode): AppResult<ImportSummary> = withContext(ioDispatcher) {
        if (authRepository.currentUser.first() != null) {
            return@withContext AppResult.Failure(AppError.Conflict(com.aetherbyte.kaban.core.common.ConflictReason.SIGNED_IN_BLOCKED))
        }
        val decodeResult = BackupSerializer.decode(input)
        if (decodeResult is AppResult.Failure) {
            return@withContext decodeResult
        }
        val doc = (decodeResult as AppResult.Success).value

        val today = LocalDate.now(clock)
        val localCurrencyCode = preferencesRepository.preferences.first().currencyCode
        val existingCategoryIds = categoryDao.getAll().map { it.id }.toSet()
        val existingGoalIds = goalDao.getAll().map { it.id }.toSet()

        val validateResult = validator.validate(
            document = doc,
            today = today,
            mode = mode,
            localCurrencyCode = localCurrencyCode,
            existingCategoryIds = existingCategoryIds,
            existingGoalIds = existingGoalIds
        )
        if (validateResult is AppResult.Failure) {
            return@withContext validateResult
        }

        try {
            var catCount = 0
            var txCount = 0
            var budgetCount = 0
            var goalCount = 0

            database.withTransaction {
                if (mode == ImportMode.REPLACE_ALL) {
                    transactionDao.deleteAll()
                    budgetDao.deleteAll()
                    goalDao.deleteAll()
                    categoryDao.deleteAll()
                    journalDao.deleteAll()

                    val categoryEntities = doc.categories.map { c ->
                        CategoryEntity(
                            id = c.id,
                            name = c.name,
                            kind = CategoryKind.valueOf(c.kind),
                            colorArgb = c.colorArgb,
                            iconKey = c.iconKey,
                            systemKey = c.systemKey,
                            isArchived = c.isArchived,
                            sortOrder = c.sortOrder,
                            createdAt = c.createdAt,
                            updatedAt = c.updatedAt
                        )
                    }
                    val goalEntities = doc.savingsGoals.map { g ->
                        SavingsGoalEntity(
                            id = g.id,
                            name = g.name,
                            targetAmountMinor = g.targetAmountMinor ?: 0L,
                            targetDate = g.targetDate?.let { LocalDate.parse(it) },
                            description = g.description,
                            colorArgb = g.colorArgb,
                            iconColorArgb = g.iconColorArgb,
                            iconKey = g.iconKey,
                            isArchived = g.isArchived,
                            createdAt = g.createdAt,
                            updatedAt = g.updatedAt
                        )
                    }
                    val budgetEntities = doc.budgets.map { b ->
                        BudgetEntity(
                            id = b.id,
                            periodType = BudgetPeriodType.valueOf(b.periodType),
                            categoryId = b.categoryId,
                            amountMinor = b.amountMinor,
                            startDate = LocalDate.parse(b.startDate),
                            endDate = if (b.endDate.isNotBlank()) LocalDate.parse(b.endDate) else null,
                            createdAt = b.createdAt,
                            updatedAt = b.updatedAt
                        )
                    }
                    val transactionEntities = doc.transactions.map { t ->
                        TransactionEntity(
                            id = t.id,
                            type = TransactionType.valueOf(t.type),
                            amountMinor = t.amountMinor,
                            occurredOn = LocalDate.parse(t.occurredOn),
                            categoryId = t.categoryId,
                            goalId = t.goalId,
                            description = t.description ?: "",
                            note = t.note,
                            createdAt = t.createdAt,
                            updatedAt = t.updatedAt
                        )
                    }
                    val journalEntities = doc.journalEntries.map { j ->
                        JournalEntryEntity(
                            id = j.id,
                            title = j.title,
                            body = j.body,
                            entryDate = j.entryDate,
                            linkedGoalId = j.linkedGoalId,
                            linkedTransactionId = j.linkedTransactionId,
                            createdAt = j.createdAt,
                            updatedAt = j.updatedAt
                        )
                    }

                    categoryDao.insertAll(categoryEntities)
                    goalDao.insertAll(goalEntities)
                    budgetDao.insertAll(budgetEntities)
                    transactionDao.insertAll(transactionEntities)
                    journalDao.insertAll(journalEntities)

                    catCount = categoryEntities.size
                    goalCount = goalEntities.size
                    budgetCount = budgetEntities.size
                    txCount = transactionEntities.size
                } else {
                    val existingCategories = categoryDao.getAll().associateBy { it.id }
                    val categoriesToInsert = mutableListOf<CategoryEntity>()
                    for (c in doc.categories) {
                        val existing = existingCategories[c.id]
                        if (existing == null || c.updatedAt > existing.updatedAt) {
                            categoriesToInsert.add(
                                CategoryEntity(
                                    id = c.id,
                                    name = c.name,
                                    kind = CategoryKind.valueOf(c.kind),
                                    colorArgb = c.colorArgb,
                                    iconKey = c.iconKey,
                                    systemKey = c.systemKey,
                                    isArchived = c.isArchived,
                                    sortOrder = c.sortOrder,
                                    createdAt = c.createdAt,
                                    updatedAt = c.updatedAt
                                )
                            )
                        }
                    }
                    categoryDao.insertAll(categoriesToInsert)
                    catCount = categoriesToInsert.size

                    val existingGoals = goalDao.getAll().associateBy { it.id }
                    val goalsToInsert = mutableListOf<SavingsGoalEntity>()
                    for (g in doc.savingsGoals) {
                        val existing = existingGoals[g.id]
                        if (existing == null || g.updatedAt > existing.updatedAt) {
                            goalsToInsert.add(
                                SavingsGoalEntity(
                                    id = g.id,
                                    name = g.name,
                                    targetAmountMinor = g.targetAmountMinor ?: 0L,
                                    targetDate = g.targetDate?.let { LocalDate.parse(it) },
                                    description = g.description,
                                    colorArgb = g.colorArgb,
                                    iconKey = g.iconKey,
                                    isArchived = g.isArchived,
                                    createdAt = g.createdAt,
                                    updatedAt = g.updatedAt
                                )
                            )
                        }
                    }
                    goalDao.insertAll(goalsToInsert)
                    goalCount = goalsToInsert.size

                    val existingBudgets = budgetDao.getAll().associateBy { it.id }
                    val budgetsToInsert = mutableListOf<BudgetEntity>()
                    for (b in doc.budgets) {
                        val existing = existingBudgets[b.id]
                        if (existing == null || b.updatedAt > existing.updatedAt) {
                            budgetsToInsert.add(
                                BudgetEntity(
                                    id = b.id,
                                    periodType = BudgetPeriodType.valueOf(b.periodType),
                                    categoryId = b.categoryId,
                                    amountMinor = b.amountMinor,
                                    startDate = LocalDate.parse(b.startDate),
                                    endDate = if (b.endDate.isNotBlank()) LocalDate.parse(b.endDate) else null,
                                    createdAt = b.createdAt,
                                    updatedAt = b.updatedAt
                                )
                            )
                        }
                    }
                    budgetDao.insertAll(budgetsToInsert)
                    budgetCount = budgetsToInsert.size

                    val existingTransactions = transactionDao.getAll().associateBy { it.id }
                    val transactionsToInsert = mutableListOf<TransactionEntity>()
                    for (t in doc.transactions) {
                        val existing = existingTransactions[t.id]
                        if (existing == null || t.updatedAt > existing.updatedAt) {
                            transactionsToInsert.add(
                                TransactionEntity(
                                    id = t.id,
                                    type = TransactionType.valueOf(t.type),
                                    amountMinor = t.amountMinor,
                                    occurredOn = LocalDate.parse(t.occurredOn),
                                    categoryId = t.categoryId,
                                    goalId = t.goalId,
                                    description = t.description ?: "",
                                    note = t.note,
                                    createdAt = t.createdAt,
                                    updatedAt = t.updatedAt
                                )
                            )
                        }
                    }
                    transactionDao.insertAll(transactionsToInsert)
                    txCount = transactionsToInsert.size

                    val existingJournals = journalDao.getAllList().associateBy { it.id }
                    val journalsToInsert = mutableListOf<JournalEntryEntity>()
                    for (j in doc.journalEntries) {
                        val existing = existingJournals[j.id]
                        if (existing == null || j.updatedAt > existing.updatedAt) {
                            journalsToInsert.add(
                                JournalEntryEntity(
                                    id = j.id,
                                    title = j.title,
                                    body = j.body,
                                    entryDate = j.entryDate,
                                    linkedGoalId = j.linkedGoalId,
                                    linkedTransactionId = j.linkedTransactionId,
                                    createdAt = j.createdAt,
                                    updatedAt = j.updatedAt
                                )
                            )
                        }
                    }
                    journalDao.insertAll(journalsToInsert)
                }
            }

            if (mode == ImportMode.REPLACE_ALL) {
                preferencesRepository.setCurrency(doc.currencyCode)
            }
            preferencesRepository.setOnboardingCompleted()

            AppResult.Success(ImportSummary(catCount, txCount, budgetCount, goalCount))
        } catch (_: Exception) {
            AppResult.Failure(AppError.Storage)
        }
    }

    override suspend fun deleteAllData(): AppResult<Unit> = withContext(ioDispatcher) {
        if (authRepository.currentUser.first() != null) {
            return@withContext AppResult.Failure(AppError.Conflict(com.aetherbyte.kaban.core.common.ConflictReason.SIGNED_IN_BLOCKED))
        }
        safeCall {
            database.withTransaction {
                transactionDao.deleteAll()
                budgetDao.deleteAll()
                goalDao.deleteAll()
                categoryDao.deleteAll()
                journalDao.deleteAll()

                val nowMs = clock.instant().toEpochMilli()
                val defaultEntities = DefaultCategories.entities(
                    resolveName = { resId -> context.getString(resId) },
                    nowMillis = nowMs
                )
                categoryDao.insertAll(defaultEntities)
            }
        }
    }
}

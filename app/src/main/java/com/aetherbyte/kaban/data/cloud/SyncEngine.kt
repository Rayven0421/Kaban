package com.aetherbyte.kaban.data.cloud

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.safeCall
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.dao.BudgetDao
import com.aetherbyte.kaban.data.local.dao.CategoryDao
import com.aetherbyte.kaban.data.local.dao.PendingDeletionDao
import com.aetherbyte.kaban.data.local.dao.SavingsGoalDao
import com.aetherbyte.kaban.data.local.dao.TransactionDao
import com.aetherbyte.kaban.domain.repository.DataManagementRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncEngine @Inject constructor(
    private val database: KabanDatabase,
    private val categoryDao: CategoryDao,
    private val savingsGoalDao: SavingsGoalDao,
    private val budgetDao: BudgetDao,
    private val transactionDao: TransactionDao,
    private val pendingDeletionDao: PendingDeletionDao,
    private val remote: RemoteDataSource,
    private val preferences: PreferencesRepository,
    private val dataManagement: DataManagementRepository,
    private val clock: Clock
) {
    private val mutex = Mutex()
    private val cursors = mutableMapOf<CloudCollection, Long>()

    suspend fun syncOnce(uid: String): AppResult<SyncResult> = mutex.withLock {
        safeCall {
            var pushedCount = 0
            var pulledCount = 0
            var skippedCount = 0

            // 1. Push pending rows
            val collections = listOf(
                CloudCollection.CATEGORIES,
                CloudCollection.GOALS,
                CloudCollection.BUDGETS,
                CloudCollection.TRANSACTIONS
            )

            for (col in collections) {
                val pendingDocs = when (col) {
                    CloudCollection.CATEGORIES -> categoryDao.pendingRows().map { it.id to Pair(CloudMapper.categoryToMap(it), it.updatedAt) }
                    CloudCollection.GOALS -> savingsGoalDao.pendingRows().map { it.id to Pair(CloudMapper.goalToMap(it), it.updatedAt) }
                    CloudCollection.BUDGETS -> budgetDao.pendingRows().map { it.id to Pair(CloudMapper.budgetToMap(it), it.updatedAt) }
                    CloudCollection.TRANSACTIONS -> transactionDao.pendingRows().map { it.id to Pair(CloudMapper.transactionToMap(it), it.updatedAt) }
                }

                if (pendingDocs.isNotEmpty()) {
                    val chunks = pendingDocs.chunked(400)
                    for (chunk in chunks) {
                        val docsToUpload = chunk.map { it.first to it.second.first }
                        val pushResult = remote.writeBatch(uid, col, docsToUpload)
                        if (pushResult is AppResult.Success) {
                            for ((id, pair) in chunk) {
                                val updatedAt = pair.second
                                when (col) {
                                    CloudCollection.CATEGORIES -> categoryDao.markSynced(id, updatedAt)
                                    CloudCollection.GOALS -> savingsGoalDao.markSynced(id, updatedAt)
                                    CloudCollection.BUDGETS -> budgetDao.markSynced(id, updatedAt)
                                    CloudCollection.TRANSACTIONS -> transactionDao.markSynced(id, updatedAt)
                                }
                                pushedCount++
                            }
                        } else if (pushResult is AppResult.Failure) {
                            throw IllegalStateException("Failed to push batch to ${col.path}")
                        }
                    }
                }
            }

            // Push pending deletions (tombstones)
            val deletions = pendingDeletionDao.getAll()
            if (deletions.isNotEmpty()) {
                val grouped = deletions.groupBy { it.entityType }
                for ((type, list) in grouped) {
                    val col = when (type.uppercase()) {
                        "CATEGORY", "CATEGORIES" -> CloudCollection.CATEGORIES
                        "GOAL", "GOALS" -> CloudCollection.GOALS
                        "BUDGET", "BUDGETS" -> CloudCollection.BUDGETS
                        "TRANSACTION", "TRANSACTIONS" -> CloudCollection.TRANSACTIONS
                        else -> continue
                    }
                    val tombstones = list.map { it.entityId to CloudMapper.tombstoneToMap(it.deletedAt) }
                    val tombResult = remote.writeTombstones(uid, col, tombstones)
                    if (tombResult is AppResult.Success) {
                        for (item in list) {
                            pendingDeletionDao.delete(item.entityType, item.entityId)
                            pushedCount++
                        }
                    } else if (tombResult is AppResult.Failure) {
                        throw IllegalStateException("Failed to push tombstones for $type")
                    }
                }
            }

            if (pushedCount > 0) {
                remote.touchChangeSignal(uid, preferences.deviceId(), clock.millis())
            }

            // Ensure profile exists
            val profileResult = remote.getProfile(uid)
            if (profileResult is AppResult.Success && profileResult.value == null) {
                val prefs = preferences.preferences.first()
                val currency = prefs.currencyCode
                val name = prefs.displayName
                remote.putProfile(uid, CloudProfile(currencyCode = currency, displayName = name, updatedAt = clock.millis()))
            }

            // 2. Pull changes
            val pulledDocsByCol = mutableMapOf<CloudCollection, MutableList<Pair<String, Map<String, Any?>>>>()
            val tombstonesByCol = mutableMapOf<CloudCollection, MutableList<Pair<String, Long>>>()

            for (col in collections) {
                val since = cursors[col] ?: 0L
                var pageToken: Any? = null
                val fetchedDocs = mutableListOf<CloudDocData>()
                do {
                    val pageResult = remote.fetchChanges(uid, col, since, 300, pageToken)
                    if (pageResult is AppResult.Success) {
                        val page = pageResult.value
                        fetchedDocs.addAll(page.docs)
                        pageToken = page.nextToken
                    } else {
                        break
                    }
                } while (pageToken != null)

                val liveList = mutableListOf<Pair<String, Map<String, Any?>>>()
                val tombList = mutableListOf<Pair<String, Long>>()
                var maxUpdatedAt = since

                for (doc in fetchedDocs) {
                    val deletedAt = (doc.fields["deletedAt"] as? Number)?.toLong()
                    val updatedAt = (doc.fields["updatedAt"] as? Number)?.toLong() ?: 0L
                    if (updatedAt > maxUpdatedAt) {
                        maxUpdatedAt = updatedAt
                    }
                    if (deletedAt != null && deletedAt > 0L) {
                        tombList.add(doc.id to deletedAt)
                    } else {
                        liveList.add(doc.id to doc.fields)
                    }
                }

                pulledDocsByCol[col] = liveList
                tombstonesByCol[col] = tombList
                pulledCount += liveList.size + tombList.size
                cursors[col] = maxUpdatedAt
            }

            // Apply inside one database transaction with conflict rules
            database.runInTransaction {
                // Apply live docs: CATEGORIES -> GOALS -> BUDGETS -> TRANSACTIONS
                val catDocs = pulledDocsByCol[CloudCollection.CATEGORIES] ?: emptyList()
                for ((id, fields) in catDocs) {
                    val existing = categoryDao.getById(id)
                    val incoming = CloudMapper.mapToCategory(id, fields, syncPending = false)
                    if (existing == null) {
                        // Check name collision
                        var finalIncoming = incoming
                        var counter = 2
                        while (true) {
                            val collisionCount = categoryDao.countByName(finalIncoming.kind, finalIncoming.name, excludeId = id)
                            if (collisionCount > 0) {
                                finalIncoming = finalIncoming.copy(name = "${incoming.name} ($counter)", syncPending = true)
                                counter++
                            } else {
                                break
                            }
                        }
                        categoryDao.upsertFromRemote(finalIncoming)
                    } else {
                        if (existing.syncPending) {
                            if (incoming.updatedAt > existing.updatedAt) {
                                categoryDao.upsertFromRemote(incoming.copy(syncPending = false))
                            }
                            // else keep local pending
                        } else {
                            if (incoming.updatedAt > existing.updatedAt) {
                                categoryDao.upsertFromRemote(incoming.copy(syncPending = false))
                            }
                        }
                    }
                }

                val goalDocs = pulledDocsByCol[CloudCollection.GOALS] ?: emptyList()
                for ((id, fields) in goalDocs) {
                    val existing = savingsGoalDao.getById(id)
                    val incoming = CloudMapper.mapToGoal(id, fields, syncPending = false)
                    if (existing == null) {
                        savingsGoalDao.upsertFromRemote(incoming)
                    } else {
                        if (existing.syncPending) {
                            if (incoming.updatedAt > existing.updatedAt) {
                                savingsGoalDao.upsertFromRemote(incoming.copy(syncPending = false))
                            }
                        } else {
                            if (incoming.updatedAt > existing.updatedAt) {
                                savingsGoalDao.upsertFromRemote(incoming.copy(syncPending = false))
                            }
                        }
                    }
                }

                val budgetDocs = pulledDocsByCol[CloudCollection.BUDGETS] ?: emptyList()
                for ((id, fields) in budgetDocs) {
                    val categoryId = fields["categoryId"] as? String
                    if (categoryId != null && categoryDao.getById(categoryId) == null) {
                        skippedCount++
                        continue // missing parent
                    }
                    val existing = budgetDao.getById(id)
                    val incoming = CloudMapper.mapToBudget(id, fields, syncPending = false)
                    if (existing == null) {
                        budgetDao.upsertFromRemote(incoming)
                    } else {
                        if (existing.syncPending) {
                            if (incoming.updatedAt > existing.updatedAt) {
                                budgetDao.upsertFromRemote(incoming.copy(syncPending = false))
                            }
                        } else {
                            if (incoming.updatedAt > existing.updatedAt) {
                                budgetDao.upsertFromRemote(incoming.copy(syncPending = false))
                            }
                        }
                    }
                }

                val txDocs = pulledDocsByCol[CloudCollection.TRANSACTIONS] ?: emptyList()
                for ((id, fields) in txDocs) {
                    val categoryId = fields["categoryId"] as? String
                    val goalId = fields["goalId"] as? String
                    if (categoryId != null && categoryDao.getById(categoryId) == null) {
                        skippedCount++
                        continue
                    }
                    if (goalId != null && savingsGoalDao.getById(goalId) == null) {
                        skippedCount++
                        continue
                    }
                    val existing = transactionDao.getById(id)
                    val incoming = CloudMapper.mapToTransaction(id, fields, syncPending = false)
                    if (existing == null) {
                        transactionDao.upsertFromRemote(incoming)
                    } else {
                        if (existing.syncPending) {
                            if (incoming.updatedAt > existing.updatedAt) {
                                transactionDao.upsertFromRemote(incoming.copy(syncPending = false))
                            }
                        } else {
                            if (incoming.updatedAt > existing.updatedAt) {
                                transactionDao.upsertFromRemote(incoming.copy(syncPending = false))
                            }
                        }
                    }
                }

                // Apply tombstones in reverse order: TRANSACTIONS -> BUDGETS -> GOALS -> CATEGORIES
                val reverseCols = collections.reversed()
                for (col in reverseCols) {
                    val tombstones = tombstonesByCol[col] ?: emptyList()
                    for ((id, deletedAt) in tombstones) {
                        when (col) {
                            CloudCollection.TRANSACTIONS -> {
                                val local = transactionDao.getById(id)
                                if (local != null) {
                                    if (deletedAt > local.updatedAt) {
                                        transactionDao.deleteById(id)
                                    }
                                }
                            }
                            CloudCollection.BUDGETS -> {
                                val local = budgetDao.getById(id)
                                if (local != null) {
                                    if (deletedAt > local.updatedAt) {
                                        budgetDao.deleteById(id)
                                    }
                                }
                            }
                            CloudCollection.GOALS -> {
                                val local = savingsGoalDao.getById(id)
                                if (local != null) {
                                    if (deletedAt > local.updatedAt) {
                                        savingsGoalDao.deleteById(id)
                                    }
                                }
                            }
                            CloudCollection.CATEGORIES -> {
                                val local = categoryDao.getById(id)
                                if (local != null) {
                                    if (deletedAt > local.updatedAt) {
                                        categoryDao.deleteById(id)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SyncResult(pushed = pushedCount, pulled = pulledCount, skipped = skippedCount)
        }
    }

    suspend fun firstSync(uid: String, choice: FirstSyncChoice): AppResult<Unit> = mutex.withLock {
        safeCall {
            when (choice) {
                FirstSyncChoice.MERGE -> {
                    categoryDao.markAllPending()
                    savingsGoalDao.markAllPending()
                    budgetDao.markAllPending()
                    transactionDao.markAllPending()
                }
                FirstSyncChoice.REPLACE_LOCAL_WITH_CLOUD -> {
                    dataManagement.deleteAllData()
                }
            }
            syncOnce(uid)
            Unit
        }
    }
}

package com.aetherbyte.kaban.test.fakes

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.data.cloud.ChangeSignal
import com.aetherbyte.kaban.data.cloud.ChangesPage
import com.aetherbyte.kaban.data.cloud.CloudCollection
import com.aetherbyte.kaban.data.cloud.CloudDocData
import com.aetherbyte.kaban.data.cloud.CloudProfile
import com.aetherbyte.kaban.data.cloud.RemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class FakeRemoteDataSource : RemoteDataSource {
    private val store = mutableMapOf<String, MutableMap<String, Map<String, Any?>>>()
    private val profiles = mutableMapOf<String, CloudProfile>()
    private val changeSignals = MutableSharedFlow<ChangeSignal?>()

    var failNext = false
    var failAfterWritesCount: Int? = null
    var writeCount = 0

    private fun checkFail(): AppResult<Unit>? {
        if (failNext) {
            failNext = false
            return AppResult.Failure(AppError.Storage)
        }
        if (failAfterWritesCount != null && writeCount >= failAfterWritesCount!!) {
            return AppResult.Failure(AppError.Storage)
        }
        return null
    }

    override suspend fun writeBatch(
        uid: String,
        collection: CloudCollection,
        docs: List<Pair<String, Map<String, Any?>>>
    ): AppResult<Unit> {
        checkFail()?.let { return it }
        writeCount++
        val path = "users/$uid/${collection.path}"
        val colMap = store.getOrPut(path) { mutableMapOf() }
        for ((id, fields) in docs) {
            val existing = colMap[id] ?: emptyMap()
            colMap[id] = existing + fields
        }
        return AppResult.Success(Unit)
    }

    override suspend fun writeTombstones(
        uid: String,
        collection: CloudCollection,
        tombstones: List<Pair<String, Map<String, Any?>>>
    ): AppResult<Unit> {
        checkFail()?.let { return it }
        writeCount++
        val path = "users/$uid/${collection.path}"
        val colMap = store.getOrPut(path) { mutableMapOf() }
        for ((id, fields) in tombstones) {
            colMap[id] = fields
        }
        return AppResult.Success(Unit)
    }

    override suspend fun fetchChanges(
        uid: String,
        collection: CloudCollection,
        sinceUpdatedAt: Long,
        pageSize: Int,
        pageToken: Any?
    ): AppResult<ChangesPage> {
        val path = "users/$uid/${collection.path}"
        val colMap = store[path] ?: emptyMap()
        val sorted = colMap.entries
            .map { CloudDocData(it.key, it.value) }
            .filter { doc ->
                val updatedAt = (doc.fields["updatedAt"] as? Number)?.toLong() ?: 0L
                updatedAt >= sinceUpdatedAt - 1
            }
            .sortedBy { (it.fields["updatedAt"] as? Number)?.toLong() ?: 0L }

        val startIndex = (pageToken as? Int) ?: 0
        val page = sorted.drop(startIndex).take(pageSize)
        val nextToken = if (startIndex + pageSize < sorted.size) startIndex + pageSize else null
        return AppResult.Success(ChangesPage(docs = page, nextToken = nextToken))
    }

    override suspend fun touchChangeSignal(
        uid: String,
        deviceId: String,
        nowMillis: Long
    ): AppResult<Unit> {
        checkFail()?.let { return it }
        changeSignals.emit(ChangeSignal(nowMillis, deviceId))
        return AppResult.Success(Unit)
    }

    override fun observeChangeSignal(uid: String): Flow<ChangeSignal?> {
        return changeSignals.asSharedFlow()
    }

    override suspend fun getProfile(uid: String): AppResult<CloudProfile?> {
        return AppResult.Success(profiles[uid])
    }

    override suspend fun putProfile(uid: String, profile: CloudProfile): AppResult<Unit> {
        checkFail()?.let { return it }
        profiles[uid] = profile
        return AppResult.Success(Unit)
    }

    override suspend fun hasAnyData(uid: String): AppResult<Boolean> {
        val userPrefix = "users/$uid/"
        val hasDocs = store.entries.any { (path, map) ->
            path.startsWith(userPrefix) && map.isNotEmpty()
        }
        return AppResult.Success(hasDocs)
    }

    override suspend fun deleteAllUserData(uid: String): AppResult<Unit> {
        val userPrefix = "users/$uid/"
        store.keys.removeIf { it.startsWith(userPrefix) }
        profiles.remove(uid)
        return AppResult.Success(Unit)
    }
}

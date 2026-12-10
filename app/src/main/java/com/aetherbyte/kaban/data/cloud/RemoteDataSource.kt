package com.aetherbyte.kaban.data.cloud

import com.aetherbyte.kaban.core.common.AppResult
import kotlinx.coroutines.flow.Flow

data class ChangesPage(
    val docs: List<CloudDocData>,
    val nextToken: Any?
)

data class CloudDocData(
    val id: String,
    val fields: Map<String, Any?>
)

data class ChangeSignal(
    val lastChangeAt: Long,
    val deviceId: String
)

interface RemoteDataSource {
    suspend fun writeBatch(uid: String, collection: CloudCollection, docs: List<Pair<String, Map<String, Any?>>>): AppResult<Unit>
    suspend fun writeTombstones(uid: String, collection: CloudCollection, tombstones: List<Pair<String, Map<String, Any?>>>): AppResult<Unit>
    suspend fun fetchChanges(uid: String, collection: CloudCollection, sinceUpdatedAt: Long, pageSize: Int = 300, pageToken: Any? = null): AppResult<ChangesPage>
    suspend fun touchChangeSignal(uid: String, deviceId: String, nowMillis: Long): AppResult<Unit>
    fun observeChangeSignal(uid: String): Flow<ChangeSignal?>
    suspend fun getProfile(uid: String): AppResult<CloudProfile?>
    suspend fun putProfile(uid: String, profile: CloudProfile): AppResult<Unit>
    suspend fun hasAnyData(uid: String): AppResult<Boolean>
    suspend fun deleteAllUserData(uid: String): AppResult<Unit>
}

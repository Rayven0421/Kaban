package com.aetherbyte.kaban.data.cloud

import android.util.Log
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.google.firebase.FirebaseException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.memoryCacheSettings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import java.util.concurrent.TimeoutException
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class FirestoreRemoteDataSource @Inject constructor(
    private val firestoreProvider: Provider<FirebaseFirestore>,
    private val availability: CloudAvailability
) : RemoteDataSource {

    init {
        if (availability.isAvailable) {
            try {
                val db = firestoreProvider.get()
                db.firestoreSettings = firestoreSettings {
                    setLocalCacheSettings(memoryCacheSettings {})
                }
            } catch (e: Exception) {
                Log.e("Kaban", "Failed to configure Firestore memory cache", e)
            }
        }
    }

    private fun db(): FirebaseFirestore {
        check(availability.isAvailable) { "Cloud unavailable" }
        return firestoreProvider.get()
    }

    private inline fun <T> safeCloudCall(block: () -> T): AppResult<T> {
        if (!availability.isAvailable) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE))
        }
        return try {
            AppResult.Success(block())
        } catch (e: FirebaseFirestoreException) {
            when (e.code) {
                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                    AppResult.Failure(AppError.Conflict(ConflictReason.OFFLINE))
                else -> AppResult.Failure(AppError.Storage)
            }
        } catch (e: TimeoutException) {
            AppResult.Failure(AppError.Conflict(ConflictReason.OFFLINE))
        } catch (e: FirebaseException) {
            AppResult.Failure(AppError.Storage)
        } catch (e: Exception) {
            AppResult.Failure(AppError.Storage)
        }
    }

    override suspend fun writeBatch(
        uid: String,
        collection: CloudCollection,
        docs: List<Pair<String, Map<String, Any?>>>
    ): AppResult<Unit> = safeCloudCall {
        withTimeout(30_000) {
            val firestore = db()
            for (chunk in docs.chunked(400)) {
                val batch = firestore.batch()
                for ((id, fields) in chunk) {
                    val ref = firestore.collection(CloudPaths.collection(uid, collection)).document(id)
                    batch.set(ref, fields, SetOptions.merge())
                }
                batch.commit().await()
            }
        }
    }

    override suspend fun writeTombstones(
        uid: String,
        collection: CloudCollection,
        tombstones: List<Pair<String, Map<String, Any?>>>
    ): AppResult<Unit> = safeCloudCall {
        withTimeout(30_000) {
            val firestore = db()
            for (chunk in tombstones.chunked(400)) {
                val batch = firestore.batch()
                for ((id, fields) in chunk) {
                    val ref = firestore.collection(CloudPaths.collection(uid, collection)).document(id)
                    batch.set(ref, fields)
                }
                batch.commit().await()
            }
        }
    }

    override suspend fun fetchChanges(
        uid: String,
        collection: CloudCollection,
        sinceUpdatedAt: Long,
        pageSize: Int,
        pageToken: Any?
    ): AppResult<ChangesPage> = safeCloudCall {
        withTimeout(30_000) {
            val firestore = db()
            var query = firestore.collection(CloudPaths.collection(uid, collection))
                .orderBy("updatedAt")
                .whereGreaterThanOrEqualTo("updatedAt", sinceUpdatedAt - 1)
                .limit(pageSize.toLong())

            if (pageToken is com.google.firebase.firestore.DocumentSnapshot) {
                query = query.startAfter(pageToken)
            }

            val snapshot: QuerySnapshot = query.get().await()
            val docs = snapshot.documents.map { doc ->
                CloudDocData(id = doc.id, fields = doc.data ?: emptyMap())
            }
            val nextToken = snapshot.documents.lastOrNull()
            ChangesPage(docs = docs, nextToken = nextToken)
        }
    }

    override suspend fun touchChangeSignal(
        uid: String,
        deviceId: String,
        nowMillis: Long
    ): AppResult<Unit> = safeCloudCall {
        withTimeout(30_000) {
            val firestore = db()
            val ref = firestore.document(CloudPaths.meta(uid))
            val map = mapOf(
                "lastChangeAt" to nowMillis,
                "lastChangeDeviceId" to deviceId
            )
            ref.set(map, SetOptions.merge()).await()
        }
    }

    override fun observeChangeSignal(uid: String): Flow<ChangeSignal?> = callbackFlow {
        if (!availability.isAvailable) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val firestore = firestoreProvider.get()
        val ref = firestore.document(CloudPaths.meta(uid))
        val listener = ref.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null || !snapshot.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            val lastChangeAt = snapshot.getLong("lastChangeAt") ?: 0L
            val deviceId = snapshot.getString("lastChangeDeviceId") ?: ""
            trySend(ChangeSignal(lastChangeAt, deviceId))
        }
        awaitClose {
            listener.remove()
        }
    }

    override suspend fun getProfile(uid: String): AppResult<CloudProfile?> = safeCloudCall {
        withTimeout(30_000) {
            val firestore = db()
            val doc = firestore.document(CloudPaths.profile(uid)).get().await()
            if (!doc.exists()) null
            else CloudMapper.mapToProfile(doc.data ?: emptyMap())
        }
    }

    override suspend fun putProfile(uid: String, profile: CloudProfile): AppResult<Unit> = safeCloudCall {
        withTimeout(30_000) {
            val firestore = db()
            val ref = firestore.document(CloudPaths.profile(uid))
            ref.set(CloudMapper.profileToMap(profile), SetOptions.merge()).await()
        }
    }

    override suspend fun hasAnyData(uid: String): AppResult<Boolean> = safeCloudCall {
        withTimeout(30_000) {
            val firestore = db()
            for (col in CloudCollection.entries) {
                val snap = firestore.collection(CloudPaths.collection(uid, col)).limit(1).get().await()
                if (!snap.isEmpty) return@withTimeout true
            }
            false
        }
    }

    override suspend fun deleteAllUserData(uid: String): AppResult<Unit> = safeCloudCall {
        withTimeout(30_000) {
            val firestore = db()
            for (col in CloudCollection.entries) {
                val ref = firestore.collection(CloudPaths.collection(uid, col))
                val snap = ref.get().await()
                for (chunk in snap.documents.chunked(400)) {
                    val batch = firestore.batch()
                    for (doc in chunk) {
                        batch.delete(doc.reference)
                    }
                    batch.commit().await()
                }
            }
            val profileRef = firestore.document(CloudPaths.profile(uid))
            if (profileRef.get().await().exists()) {
                profileRef.delete().await()
            }
            val metaRef = firestore.document(CloudPaths.meta(uid))
            if (metaRef.get().await().exists()) {
                metaRef.delete().await()
            }
        }
    }
}

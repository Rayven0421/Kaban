package com.aetherbyte.kaban.data.backup

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

object BackupSerializer {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun encode(document: BackupDocument, out: OutputStream) {
        val jsonString = json.encodeToString(BackupDocument.serializer(), document)
        out.write(jsonString.toByteArray(Charsets.UTF_8))
        out.flush()
    }

    fun decode(input: InputStream): AppResult<BackupDocument> {
        return try {
            val jsonString = input.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (jsonString.isBlank()) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
            }
            val document = json.decodeFromString(BackupDocument.serializer(), jsonString)
            AppResult.Success(document)
        } catch (_: Exception) {
            AppResult.Failure(AppError.Conflict(ConflictReason.BACKUP_INVALID))
        }
    }
}

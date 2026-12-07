package com.aetherbyte.kaban.domain.repository

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.ImportMode
import com.aetherbyte.kaban.domain.model.ImportSummary
import java.io.InputStream
import java.io.OutputStream

interface DataManagementRepository {
    suspend fun exportBackup(out: OutputStream): AppResult<Unit>
    suspend fun importBackup(input: InputStream, mode: ImportMode): AppResult<ImportSummary>
    suspend fun deleteAllData(): AppResult<Unit>
}

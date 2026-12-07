package com.aetherbyte.kaban.fakes

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.ImportMode
import com.aetherbyte.kaban.domain.model.ImportSummary
import com.aetherbyte.kaban.domain.repository.DataManagementRepository
import java.io.InputStream
import java.io.OutputStream

class FakeDataManagementRepository : DataManagementRepository {

    var failNext: AppError? = null
    var exportedCount = 0
    var importedCount = 0
    var deletedAllCount = 0

    var importSummaryToReturn = ImportSummary(
        categories = 0,
        transactions = 0,
        budgets = 0,
        goals = 0
    )

    private fun checkFailNext(): AppResult.Failure? {
        val error = failNext
        if (error != null) {
            failNext = null
            return AppResult.Failure(error)
        }
        return null
    }

    override suspend fun exportBackup(out: OutputStream): AppResult<Unit> {
        checkFailNext()?.let { return it }
        exportedCount++
        return AppResult.Success(Unit)
    }

    override suspend fun importBackup(input: InputStream, mode: ImportMode): AppResult<ImportSummary> {
        checkFailNext()?.let { return it }
        importedCount++
        return AppResult.Success(importSummaryToReturn)
    }

    override suspend fun deleteAllData(): AppResult<Unit> {
        checkFailNext()?.let { return it }
        deletedAllCount++
        return AppResult.Success(Unit)
    }
}

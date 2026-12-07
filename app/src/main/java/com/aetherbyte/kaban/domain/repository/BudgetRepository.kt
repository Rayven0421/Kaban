package com.aetherbyte.kaban.domain.repository

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.Budget
import com.aetherbyte.kaban.domain.model.BudgetInput
import com.aetherbyte.kaban.domain.model.BudgetProgress
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

interface BudgetRepository {
    fun observeProgress(month: YearMonth): Flow<List<BudgetProgress>>
    suspend fun getById(id: String): Budget?
    suspend fun create(input: BudgetInput): AppResult<Budget>
    suspend fun changeMonthlyAmount(id: String, newAmountMinor: Long, effectiveMonth: YearMonth): AppResult<Unit>
    suspend fun updateCustom(id: String, input: BudgetInput): AppResult<Budget>
    suspend fun endMonthly(id: String, fromMonth: YearMonth): AppResult<Unit>
    suspend fun delete(id: String): AppResult<Unit>
}

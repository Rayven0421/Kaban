package com.aetherbyte.kaban.domain.repository

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.GoalInput
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.model.SavingsGoal
import kotlinx.coroutines.flow.Flow

interface SavingsRepository {
    fun observeGoals(includeArchived: Boolean = false): Flow<List<GoalProgress>>
    fun observeGoal(id: String): Flow<GoalProgress?>
    suspend fun getGoal(id: String): SavingsGoal?
    suspend fun create(input: GoalInput): AppResult<SavingsGoal>
    suspend fun update(id: String, input: GoalInput): AppResult<SavingsGoal>
    suspend fun setArchived(id: String, archived: Boolean): AppResult<Unit>
    suspend fun delete(id: String): AppResult<Unit>
}

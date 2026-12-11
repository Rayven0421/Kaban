package com.aetherbyte.kaban.fakes

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.calc.GoalCalculator
import com.aetherbyte.kaban.domain.model.GoalInput
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.model.SavingsGoal
import com.aetherbyte.kaban.domain.repository.SavingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

class FakeSavingsRepository(
    initialGoals: List<SavingsGoal> = emptyList(),
    private val clock: Clock = Clock.systemDefaultZone(),
    private val fakeTransactionRepository: FakeTransactionRepository? = null
) : SavingsRepository {

    val goalsState = MutableStateFlow(initialGoals)
    var failNext: AppError? = null
    private val calculator = GoalCalculator()

    private fun checkFailNext(): AppResult.Failure? {
        val error = failNext
        if (error != null) {
            failNext = null
            return AppResult.Failure(error)
        }
        return null
    }

    override fun observeGoals(includeArchived: Boolean): Flow<List<GoalProgress>> {
        val savedByGoalFlow: Flow<Map<String, Long>> = fakeTransactionRepository?.observeSavedByGoal() ?: MutableStateFlow(emptyMap())
        return combine(goalsState, savedByGoalFlow) { goals, savedMap ->
            val today = LocalDate.now(clock)
            goals.map { goal ->
                val saved = savedMap[goal.id] ?: 0L
                calculator.progress(goal, saved, today)
            }.filter { includeArchived || !it.goal.isArchived }
        }
    }

    override fun observeGoal(id: String): Flow<GoalProgress?> {
        val savedByGoalFlow: Flow<Map<String, Long>> = fakeTransactionRepository?.observeSavedByGoal() ?: MutableStateFlow(emptyMap())
        return combine(goalsState, savedByGoalFlow) { goals, savedMap ->
            val goal = goals.firstOrNull { it.id == id } ?: return@combine null
            val today = LocalDate.now(clock)
            val saved = savedMap[goal.id] ?: 0L
            calculator.progress(goal, saved, today)
        }
    }

    override suspend fun getGoal(id: String): SavingsGoal? {
        return goalsState.value.firstOrNull { it.id == id }
    }

    override suspend fun create(input: GoalInput): AppResult<SavingsGoal> {
        checkFailNext()?.let { return it }

        val trimmedName = input.name.trim()
        if (goalsState.value.any { it.name.equals(trimmedName, ignoreCase = true) }) {
            return AppResult.Failure(
                AppError.Validation(listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_DUPLICATE)))
            )
        }

        val newGoal = SavingsGoal(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            targetAmountMinor = input.targetAmountMinor ?: 0L,
            targetDate = input.targetDate,
            description = input.description,
            colorArgb = input.colorArgb,
            iconColorArgb = input.iconColorArgb,
            iconKey = input.iconKey,
            isArchived = false,
            createdAt = clock.millis(),
            updatedAt = clock.millis()
        )
        goalsState.value = goalsState.value + newGoal
        return AppResult.Success(newGoal)
    }

    override suspend fun update(id: String, input: GoalInput): AppResult<SavingsGoal> {
        checkFailNext()?.let { return it }

        val existing = getGoal(id) ?: return AppResult.Failure(AppError.NotFound)

        val trimmedName = input.name.trim()
        if (goalsState.value.any { it.id != id && it.name.equals(trimmedName, ignoreCase = true) }) {
            return AppResult.Failure(
                AppError.Validation(listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_DUPLICATE)))
            )
        }

        val updated = existing.copy(
            name = trimmedName,
            targetAmountMinor = input.targetAmountMinor ?: existing.targetAmountMinor,
            targetDate = input.targetDate,
            description = input.description,
            colorArgb = input.colorArgb,
            iconColorArgb = input.iconColorArgb,
            iconKey = input.iconKey,
            updatedAt = clock.millis()
        )
        goalsState.value = goalsState.value.map { if (it.id == id) updated else it }
        return AppResult.Success(updated)
    }

    override suspend fun setArchived(id: String, archived: Boolean): AppResult<Unit> {
        checkFailNext()?.let { return it }

        val existing = getGoal(id) ?: return AppResult.Failure(AppError.NotFound)
        val updated = existing.copy(isArchived = archived, updatedAt = clock.millis())
        goalsState.value = goalsState.value.map { if (it.id == id) updated else it }
        return AppResult.Success(Unit)
    }

    override suspend fun delete(id: String): AppResult<Unit> {
        checkFailNext()?.let { return it }

        if (getGoal(id) == null) return AppResult.Failure(AppError.NotFound)
        goalsState.value = goalsState.value.filter { it.id != id }
        fakeTransactionRepository?.deleteByGoalId(id)
        return AppResult.Success(Unit)
    }
}

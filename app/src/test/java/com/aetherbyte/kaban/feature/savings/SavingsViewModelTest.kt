package com.aetherbyte.kaban.feature.savings

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.fakes.FakeSavingsRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import com.aetherbyte.kaban.fakes.TestFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = FixedClock(TestFixtures.FX_TODAY)
    private lateinit var fakeSavingsRepo: FakeSavingsRepository
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        val archivedGoal = TestFixtures.goalLaptop.copy(id = "archived", isArchived = true)
        fakeSavingsRepo = FakeSavingsRepository(listOf(TestFixtures.goalEmergency, archivedGoal), clock)
        savedStateHandle = SavedStateHandle()
    }

    @Test
    fun init_hidesArchivedGoalsByDefault() = runTest {
        val viewModel = SavingsViewModel(savedStateHandle, fakeSavingsRepo)

        viewModel.uiState.test {
            val state = awaitItem()
            val goalsState = if (state.goals is UiState.Loading) awaitItem() else state
            val goals = (goalsState.goals as UiState.Content).data

            assertFalse(goalsState.showArchived)
            assertEquals(1, goals.size)
            assertEquals("Emergency fund", goals[0].goal.name)
        }
    }

    @Test
    fun onToggleArchived_showsArchivedGoals() = runTest {
        val viewModel = SavingsViewModel(savedStateHandle, fakeSavingsRepo)

        viewModel.uiState.test {
            val state = awaitItem()
            if (state.goals is UiState.Loading) awaitItem()

            viewModel.onToggleArchived()

            val toggledState = awaitItem()
            val goalsState = if (toggledState.goals is UiState.Loading) awaitItem() else toggledState
            val goals = (goalsState.goals as UiState.Content).data

            assertTrue(goalsState.showArchived)
            assertEquals(2, goals.size)
        }
    }
}

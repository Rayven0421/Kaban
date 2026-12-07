package com.aetherbyte.kaban.feature.savings.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.aetherbyte.kaban.fakes.FakeCategoryRepository
import com.aetherbyte.kaban.fakes.FakeSavingsRepository
import com.aetherbyte.kaban.fakes.FakeTransactionRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import com.aetherbyte.kaban.fakes.TestFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GoalDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val clock = FixedClock(TestFixtures.FX_TODAY)
    private lateinit var fakeCategoryRepo: FakeCategoryRepository
    private lateinit var fakeTxRepo: FakeTransactionRepository
    private lateinit var fakeSavingsRepo: FakeSavingsRepository
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        fakeCategoryRepo = FakeCategoryRepository(TestFixtures.defaultCategories)
        fakeTxRepo = FakeTransactionRepository(TestFixtures.fixtureItems, fakeCategoryRepo)
        fakeSavingsRepo = FakeSavingsRepository(listOf(TestFixtures.goalLaptop), clock, fakeTxRepo)
        savedStateHandle = SavedStateHandle(mapOf("goalId" to TestFixtures.goalLaptop.id))
    }

    @Test
    fun init_loadsGoalAndTransactions() = runTest {
        val viewModel = GoalDetailViewModel(savedStateHandle, fakeSavingsRepo, fakeTxRepo, com.aetherbyte.kaban.core.common.SnackbarController())

        viewModel.uiState.test {
            val state = awaitItem()
            val loaded = if (state.isLoading) awaitItem() else state

            assertNotNull(loaded.goalProgress)
            assertEquals("Laptop", loaded.goalProgress!!.goal.name)
        }
    }

    @Test
    fun onDelete_deletesGoalAndEmitsCloseEvent() = runTest {
        val viewModel = GoalDetailViewModel(savedStateHandle, fakeSavingsRepo, fakeTxRepo, com.aetherbyte.kaban.core.common.SnackbarController())

        viewModel.events.test {
            viewModel.onDelete()
            assertEquals(GoalDetailEvent.Close, awaitItem())
        }
    }
}

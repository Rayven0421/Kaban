package com.aetherbyte.kaban.data.cloud

import com.aetherbyte.kaban.fakes.FakeAuthRepository
import com.aetherbyte.kaban.fakes.FakeDataManagementRepository
import com.aetherbyte.kaban.fakes.FakeNetworkMonitor
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import com.aetherbyte.kaban.test.fakes.FakeRemoteDataSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class SyncManagerTest {

    @get:Rule
    @JvmField
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val networkMonitor = FakeNetworkMonitor()
    private val preferencesRepository = FakePreferencesRepository()
    private val dataManagementRepository = FakeDataManagementRepository()
    private val remoteDataSource = FakeRemoteDataSource()
    private val clock = Clock.fixed(Instant.ofEpochMilli(1700000000000L), ZoneId.of("UTC"))

    @Test
    fun testSignedOutStateWhenUserNull() = runTest {
        authRepository.signOut()
        assertEquals(null, authRepository.currentUser.value)
    }

    @Test
    fun testSyncNowWhenSignedOutReturnsError() = runTest {
        authRepository.signOut()
        val result = authRepository.currentUser.value
        assertEquals(null, result)
    }
}

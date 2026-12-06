package com.aetherbyte.kaban.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.aetherbyte.kaban.domain.model.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class PreferencesDataSourceTest {

    @get:Rule
    @JvmField
    val tmpFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    fun setUp() {
        tmpFolder.create()
    }

    private fun createDataSource(): Pair<PreferencesDataSource, androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>> {
        val file = tmpFolder.newFile("test_preferences_${System.nanoTime()}.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { file }
        )
        val dataSource = PreferencesDataSource(dataStore)
        return Pair(dataSource, dataStore)
    }

    @Test
    fun testDefaultPreferences() = runTest {
        val (dataSource, _) = createDataSource()
        val prefs = dataSource.preferences.first()

        assertEquals(ThemeMode.SYSTEM, prefs.themeMode)
        assertEquals("PHP", prefs.currencyCode)
        assertFalse(prefs.onboardingCompleted)
        assertNull(prefs.lastBackupAtEpochMs)
    }

    @Test
    fun testSetThemeMode() = runTest {
        val (dataSource, _) = createDataSource()

        dataSource.setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, dataSource.preferences.first().themeMode)

        dataSource.setThemeMode(ThemeMode.LIGHT)
        assertEquals(ThemeMode.LIGHT, dataSource.preferences.first().themeMode)
    }

    @Test
    fun testSetCurrency() = runTest {
        val (dataSource, _) = createDataSource()

        dataSource.setCurrency("USD")
        assertEquals("USD", dataSource.preferences.first().currencyCode)
    }

    @Test
    fun testSetOnboardingCompleted() = runTest {
        val (dataSource, _) = createDataSource()

        dataSource.setOnboardingCompleted(true)
        assertTrue(dataSource.preferences.first().onboardingCompleted)
    }

    @Test
    fun testSetLastBackupAt() = runTest {
        val (dataSource, _) = createDataSource()

        val timestamp = 1700000000000L
        dataSource.setLastBackupAt(timestamp)
        assertEquals(timestamp, dataSource.preferences.first().lastBackupAtEpochMs)
    }

    @Test
    fun testUnknownThemeModeFallback() = runTest {
        val (dataSource, dataStore) = createDataSource()

        dataStore.edit { prefs ->
            prefs[stringPreferencesKey("theme_mode")] = "CORRUPT_THEME_NAME"
        }

        val prefs = dataSource.preferences.first()
        assertEquals(ThemeMode.SYSTEM, prefs.themeMode)
    }
}

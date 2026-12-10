package com.aetherbyte.kaban.feature.account

import com.aetherbyte.kaban.domain.model.AccountInspection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstSyncPromptTest {

    @Test
    fun testNoneWhenBothEmpty() {
        val inspection = AccountInspection(
            cloudCurrency = null,
            cloudHasData = false,
            localHasData = false,
            lastSyncedUid = null
        )
        val prompt = inspection.toFirstSyncPrompt("uid1", "PHP")
        assertEquals(FirstSyncPrompt.None, prompt)
    }

    @Test
    fun testCurrencyMismatch() {
        val inspection = AccountInspection(
            cloudCurrency = "USD",
            cloudHasData = true,
            localHasData = true,
            lastSyncedUid = null
        )
        val prompt = inspection.toFirstSyncPrompt("uid1", "PHP")
        assertTrue(prompt is FirstSyncPrompt.CurrencyMismatch)
        val mismatch = prompt as FirstSyncPrompt.CurrencyMismatch
        assertEquals("USD", mismatch.cloudCurrency)
        assertEquals("PHP", mismatch.localCurrency)
    }

    @Test
    fun testOtherAccountData() {
        val inspection = AccountInspection(
            cloudCurrency = "PHP",
            cloudHasData = true,
            localHasData = true,
            lastSyncedUid = "uid2"
        )
        val prompt = inspection.toFirstSyncPrompt("uid1", "PHP")
        assertTrue(prompt is FirstSyncPrompt.OtherAccountData)
        val other = prompt as FirstSyncPrompt.OtherAccountData
        assertEquals("uid2", other.previousUid)
    }

    @Test
    fun testMergeAutomaticallyWhenGuestDataSameCurrency() {
        val inspection = AccountInspection(
            cloudCurrency = "PHP",
            cloudHasData = true,
            localHasData = true,
            lastSyncedUid = null
        )
        val prompt = inspection.toFirstSyncPrompt("uid1", "PHP")
        assertEquals(FirstSyncPrompt.None, prompt)
    }
}

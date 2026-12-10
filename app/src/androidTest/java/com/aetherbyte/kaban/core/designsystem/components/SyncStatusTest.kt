package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.SyncState
import com.aetherbyte.kaban.domain.model.SyncStatus
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SyncStatusTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testSyncStatusChipIdleZeroPending() {
        var clicked = false
        composeTestRule.setContent {
            KabanTheme {
                SyncStatusChip(
                    status = SyncStatus(state = SyncState.IDLE, pendingCount = 0),
                    onClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Synced").assertExists()
        composeTestRule.onNodeWithText("Synced").performClick()
        assertTrue(clicked)
    }

    @Test
    fun testSyncStatusChipIdlePending() {
        composeTestRule.setContent {
            KabanTheme {
                SyncStatusChip(
                    status = SyncStatus(state = SyncState.IDLE, pendingCount = 5),
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("5 changes waiting").assertExists()
    }

    @Test
    fun testSyncStatusIcon() {
        composeTestRule.setContent {
            KabanTheme {
                SyncStatusIcon(
                    status = SyncStatus(state = SyncState.SYNCING, pendingCount = 0),
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Syncing…").assertExists()
    }
}

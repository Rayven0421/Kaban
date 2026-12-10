package com.aetherbyte.kaban.data.cloud

import com.aetherbyte.kaban.test.fakes.FakeRemoteDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FakeRemoteDataSourceTest {

    @Test
    fun testPagingAndOrdering() = runTest {
        val remote = FakeRemoteDataSource()
        val uid = "user_1"
        val docs = (1..350).map { i ->
            "doc_$i" to mapOf("updatedAt" to 1000L, "value" to i)
        }
        remote.writeBatch(uid, CloudCollection.CATEGORIES, docs)

        val page1 = remote.fetchChanges(uid, CloudCollection.CATEGORIES, sinceUpdatedAt = 0L, pageSize = 300)
        require(page1 is com.aetherbyte.kaban.core.common.AppResult.Success)
        assertEquals(300, page1.value.docs.size)
        assertNotNull(page1.value.nextToken)

        val page2 = remote.fetchChanges(uid, CloudCollection.CATEGORIES, sinceUpdatedAt = 0L, pageSize = 300, pageToken = page1.value.nextToken)
        require(page2 is com.aetherbyte.kaban.core.common.AppResult.Success)
        assertEquals(50, page2.value.docs.size)
        assertNull(page2.value.nextToken)
    }
}

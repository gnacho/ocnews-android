package app.ocnews.sync

import app.ocnews.data.local.FolderEntity
import app.ocnews.data.remote.NewsApi
import app.ocnews.data.remote.dto.FeedDto
import app.ocnews.data.remote.dto.FeedsResponse
import app.ocnews.data.remote.dto.ItemDto
import app.ocnews.data.remote.dto.ItemsResponse
import app.ocnews.data.remote.dto.MarkMultipleRequest
import app.ocnews.data.repo.NewsRepository
import app.ocnews.data.session.Session
import app.ocnews.testutil.FakeFeedDao
import app.ocnews.testutil.FakeFolderDao
import app.ocnews.testutil.FakeItemDao
import app.ocnews.testutil.FakeNewsApi
import app.ocnews.testutil.FakeSessionStore
import app.ocnews.testutil.feed
import app.ocnews.testutil.item
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncStateTest {
    private val server = FakeNewsApi()
    private val items = FakeItemDao()
    private val feeds = FakeFeedDao()
    private val folders = FakeFolderDao()

    private suspend fun repo(api: NewsApi) = NewsRepository(
        FakeSessionStore().apply { save(Session("https://example.com", "alice", "token")) },
        folders, feeds, items, { api },
    )

    @Test
    fun `mark all read without connection is sent by the next sync`() = runTest {
        items.items += item(1, unread = true)
        items.items += item(2, unread = false, unreadPending = true)
        var online = false
        val api = object : NewsApi by server {
            override suspend fun markReadMultiple(body: MarkMultipleRequest) {
                if (!online) throw IOException("offline")
                server.markReadMultiple(body)
            }
        }
        val repo = repo(api)

        runCatching { repo.markAllRead() }
        assertFalse(items.items.any { it.unread })
        online = true
        repo.sync()

        assertEquals(listOf(listOf(1L, 2L)), server.markReadCalls)
        assertEquals(emptyList<Any>(), items.getPendingUnread())
    }

    @Test
    fun `a change made while articles are downloaded is kept`() = runTest {
        items.items += item(1, unread = true)
        val api = object : NewsApi by server {
            override suspend fun itemsUpdated(lastModified: Long, type: Int, id: Long): ItemsResponse {
                items.items[0] = items.items[0].copy(unread = false, unreadPending = true, starred = true, starredPending = true)
                return ItemsResponse(listOf(ItemDto(id = 1, title = "new title", feedId = 1, unread = true, lastModified = 9)))
            }
        }

        SyncEngine(api, folders, feeds, items).incrementalSync()

        val row = items.items.single()
        assertEquals("new title", row.title)
        assertFalse(row.unread)
        assertTrue(row.starred && row.unreadPending && row.starredPending)
    }

    @Test
    fun `a change made while the previous one is sent stays pending`() = runTest {
        items.items += item(1, unread = false, unreadPending = true)
        val api = object : NewsApi by server {
            override suspend fun markReadMultiple(body: MarkMultipleRequest) {
                items.items[0] = items.items[0].copy(unread = true, unreadPending = true)
            }
        }

        SyncEngine(api, folders, feeds, items).pushPendingState()

        assertTrue(items.items.single().unreadPending)
    }

    @Test
    fun `feeds and folders deleted elsewhere go away with their articles`() = runTest {
        feeds.feedRows.value = listOf(feed(1), feed(2))
        folders.folders += FolderEntity(5, "Old")
        items.items += item(1, unread = true).copy(feedId = 1)
        items.items += item(2, unread = true).copy(feedId = 2)
        server.feedsResponse = FeedsResponse(listOf(FeedDto(id = 2, url = "http://feed2", title = "two")))

        SyncEngine(server, folders, feeds, items).incrementalSync()

        assertEquals(listOf(2L), feeds.feedRows.value.map { it.id })
        assertEquals(listOf(2L), items.items.map { it.id })
        assertEquals(emptyList<Any>(), folders.folders)
    }

    @Test
    fun `a sync with thousands of articles stays under the SQL limit`() = runTest {
        server.itemsUpdatedResponse = ItemsResponse(
            (1L..2500L).map { ItemDto(id = it, title = "t$it", feedId = 1, unread = true, lastModified = it) }
        )

        val result = SyncEngine(server, folders, feeds, items).incrementalSync()

        assertEquals(2500, result.newItems.size)
    }
}

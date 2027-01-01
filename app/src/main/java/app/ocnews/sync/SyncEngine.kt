package app.ocnews.sync

import app.ocnews.data.local.FeedDao
import app.ocnews.data.local.FolderDao
import app.ocnews.data.local.ItemDao
import app.ocnews.data.local.ItemEntity
import app.ocnews.data.remote.NewsApi
import app.ocnews.data.remote.dto.MarkMultipleRequest
import app.ocnews.data.settings.ReadState
import app.ocnews.data.toEntity
import app.ocnews.util.resolveUrl
import kotlinx.coroutines.flow.first

// Orchestrates the v1.3 sync protocol against the local DAOs.
// Pure Kotlin: testable in the JVM with fakes.
class SyncEngine(
    private val api: NewsApi,
    private val folderDao: FolderDao,
    private val feedDao: FeedDao,
    private val itemDao: ItemDao,
    private val resolveUrl: (String) -> String = { it },
) {
    data class SyncResult(val newItems: List<ItemEntity> = emptyList())

    suspend fun initialSync(): SyncResult {
        refreshFoldersAndFeeds()
        val known = itemDao.knownIds().toSet()

        // Unread items: type=3 (all), getRead=false, batchSize=-1, oldest first.
        val unread = api.items(
            type = 3,
            getRead = false,
            readState = ReadState.UNREAD.wire,
            batchSize = -1,
            oldestFirst = true,
        )
        itemDao.upsertFromServer(unread.items.map { it.toEntity() })

        // Read items. The list is filtered over Room, so without this the
        // "Read" state would show an almost empty archive on a fresh install -
        // only what /items/updated happened to report since (#172). Bounded, so
        // a long-standing account does not spend its first sync on history it
        // may never open; the newest are the ones anybody goes looking for.
        val read = api.items(
            type = 3,
            getRead = true,
            readState = ReadState.READ.wire,
            batchSize = READ_BACKLOG,
            oldestFirst = false,
        )
        // A server that does not know readState answers getRead=true with read
        // AND unread, so filter rather than trusting the response.
        itemDao.upsertFromServer(read.items.filter { !it.unread }.map { it.toEntity() })

        // Starred items (may include read ones).
        val starred = api.items(type = 2, getRead = true, batchSize = -1, oldestFirst = true)
        itemDao.upsertFromServer(starred.items.map { it.toEntity() })
        return SyncResult(newEntries(known))
    }

    suspend fun incrementalSync(): SyncResult {
        // Folders and feeds have no incremental endpoint in v1.3, so refresh them
        // on every sync to pick up remote changes from other clients.
        refreshFoldersAndFeeds()
        val known = itemDao.knownIds().toSet()

        val watermark = itemDao.getHighestLastModified() ?: 0L
        val updated = api.itemsUpdated(lastModified = watermark)
        itemDao.upsertFromServer(updated.items.map { it.toEntity() })
        return SyncResult(newEntries(known))
    }

    // Rows inserted by this sync: ids present now that were not there before.
    private suspend fun newEntries(known: Set<Long>): List<ItemEntity> =
        itemDao.knownIds().filter { it !in known }.chunked(ItemDao.MAX_SQL_IDS).flatMap { itemDao.getByIds(it) }

    private suspend fun refreshFoldersAndFeeds() {
        // Read before asking the server, so a feed added here in the meantime is
        // not taken for one that was deleted there.
        val localFolders = folderDao.getAll().first().map { it.id }
        val localFeeds = feedDao.getAll().first().map { it.id }
        val folders = api.folders()
        val feeds = api.feeds()
        folderDao.upsertAll(folders.folders.map { it.toEntity() })
        feedDao.upsertAll(
            feeds.feeds.map { it.toEntity().copy(faviconLink = resolveUrl(it.faviconLink.orEmpty())) }
        )
        for (id in localFolders - folders.folders.map { it.id }.toSet()) folderDao.deleteById(id)
        for (id in localFeeds - feeds.feeds.map { it.id }.toSet()) {
            itemDao.deleteByFeed(id)
            feedDao.deleteById(id)
        }
    }

    // Local rotation: keeps the database under MAX_LOCAL_ITEMS, dropping the
    // oldest read and unstarred rows. An unread or starred article is never a
    // candidate, so the database can stay over the ceiling when everything is
    // unread, which is how News behaves.
    suspend fun pruneLocalDatabase() {
        val total = itemDao.count()
        val over = total - MAX_LOCAL_ITEMS
        if (over <= 0) return
        val victims = itemDao.getOldestReadUnstarred(over)
        for (batch in victims.chunked(BATCH_SIZE)) {
            itemDao.deleteByIds(batch)
        }
    }

    // Drains pending read/unread and star/unstar changes to the server.
    // Pending flags are cleared only after a successful server ack.
    suspend fun pushPendingState() {
        val unreadPending = itemDao.getPendingUnread()
        val (toUnread, toRead) = unreadPending.partition { it.unread }
        for (batch in toUnread.map { it.id }.chunked(BATCH_SIZE)) {
            api.markUnreadMultiple(MarkMultipleRequest(batch))
            itemDao.clearUnreadPending(batch, unread = true)
        }
        for (batch in toRead.map { it.id }.chunked(BATCH_SIZE)) {
            api.markReadMultiple(MarkMultipleRequest(batch))
            itemDao.clearUnreadPending(batch, unread = false)
        }

        val starredPending = itemDao.getPendingStarred()
        val (toStar, toUnstar) = starredPending.partition { it.starred }
        for (batch in toStar.map { it.id }.chunked(BATCH_SIZE)) {
            api.markStarMultiple(MarkMultipleRequest(batch))
            itemDao.clearStarredPending(batch, starred = true)
        }
        for (batch in toUnstar.map { it.id }.chunked(BATCH_SIZE)) {
            api.markUnstarMultiple(MarkMultipleRequest(batch))
            itemDao.clearStarredPending(batch, starred = false)
        }
    }

    companion object {
        const val BATCH_SIZE = 300

        // Local database ceiling (same value as Nextcloud News Android's
        // Constants.maxItemsCount). Over it, the oldest read and unstarred
        // articles are dropped; an unread or starred one never is.
        const val MAX_LOCAL_ITEMS = 5000

        // How many read articles the first sync brings down. The unread pull
        // above is unbounded because unread is what the app is for; history is
        // not, so it gets a ceiling. Two months of heavy reading, roughly, and
        // the server prunes past its own retention anyway.
        const val READ_BACKLOG = 500
    }
}

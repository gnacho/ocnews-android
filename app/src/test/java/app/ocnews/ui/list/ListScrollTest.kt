package app.ocnews.ui.list

import app.ocnews.data.local.ItemSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ListScrollTest {

    private fun item(id: Long) = ItemSummary(
        id = id,
        url = "https://example.com/$id",
        title = "Title $id",
        author = "",
        pubDate = 0L,
        feedId = 1L,
        unread = true,
        starred = false,
        rtl = false,
        mediaThumbnail = null,
        thumbnailUrl = null,
    )

    @Test
    fun `no target when the reader stays on the article opened from the list`() {
        assertNull(readerScrollTarget(listOf(item(1), item(2)), anchorId = 1L, currentId = 1L))
    }

    @Test
    fun `target is the final article when the reader swiped to another one`() {
        assertEquals(
            2,
            readerScrollTarget(listOf(item(1), item(2), item(3)), anchorId = 1L, currentId = 3L),
        )
    }

    @Test
    fun `no target when the final article is no longer in the list`() {
        assertNull(readerScrollTarget(listOf(item(1), item(2)), anchorId = 1L, currentId = 9L))
    }

    @Test
    fun `no target without both ids`() {
        assertNull(readerScrollTarget(listOf(item(1)), anchorId = null, currentId = 1L))
        assertNull(readerScrollTarget(listOf(item(1)), anchorId = 1L, currentId = null))
    }
}

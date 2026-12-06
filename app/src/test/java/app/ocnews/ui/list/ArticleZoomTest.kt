package app.ocnews.ui.list

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Rules the reader must honour, whatever the container does:
 * - a tap never changes article
 * - the article keeps its zoom when the pager moves
 * - a magnified article always has somewhere to move until it reaches its edge
 */
class ArticleZoomTest {

    @Test
    fun `a tap is not a drag`() {
        // 0 px of movement, below the touch slop: nothing may page.
        assertFalse(shouldPage(0f, 0f, slop = 8f))
    }

    @Test
    fun `a sideways drag past the slop pages`() {
        assertTrue(shouldPage(dx = -120f, dy = 4f, slop = 8f))
    }

    @Test
    fun `a vertical drag never pages`() {
        assertFalse(shouldPage(dx = 10f, dy = -300f, slop = 8f))
    }
}

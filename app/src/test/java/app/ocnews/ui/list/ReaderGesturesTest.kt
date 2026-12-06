package app.ocnews.ui.list

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReaderGesturesTest {

    @Test
    fun `a tap decides nothing`() {
        assertEquals(DragAxis.NONE, dragAxis(3f, 2f, slop = 8f))
        assertEquals(DragAxis.NONE, dragAxis(0f, 0f, slop = 8f))
    }

    @Test
    fun `a vertical scroll is never a page`() {
        assertEquals(DragAxis.VERTICAL, dragAxis(10f, -400f, slop = 8f))
        assertFalse(pagerShouldTake(DragAxis.VERTICAL, 1f, false, false))
        assertFalse(pagerShouldTake(DragAxis.VERTICAL, 2f, false, false))
    }

    @Test
    fun `a sideways drag at normal size pages`() {
        assertEquals(DragAxis.HORIZONTAL, dragAxis(-300f, 4f, slop = 8f))
        assertTrue(pagerShouldTake(DragAxis.HORIZONTAL, 1f, false, false))
    }

    @Test
    fun `a magnified article keeps the drag while it can move`() {
        assertFalse(pagerShouldTake(DragAxis.HORIZONTAL, 2f, canScrollLeft = true, canScrollRight = false))
        assertFalse(pagerShouldTake(DragAxis.HORIZONTAL, 2f, canScrollLeft = false, canScrollRight = true))
    }

    @Test
    fun `a magnified article at its edge pages`() {
        assertTrue(pagerShouldTake(DragAxis.HORIZONTAL, 2f, canScrollLeft = false, canScrollRight = false))
    }
}

package app.ocnews.ui.list

import org.junit.Assert.assertEquals
import org.junit.Test

class ReaderZoomTest {

    @Test
    fun `pinch magnifies the article`() {
        val state = ReaderZoomState()
        state.applyPinch(centroidX = 500f, zoomFactor = 2f, viewportWidth = 1000f)
        assertEquals(2f, state.zoom, 0.001f)
    }

    @Test
    fun `zoom never goes above the maximum`() {
        val state = ReaderZoomState()
        state.applyPinch(centroidX = 500f, zoomFactor = 10f, viewportWidth = 1000f)
        assertEquals(READER_MAX_ZOOM, state.zoom, 0.001f)
    }

    @Test
    fun `zoom never goes below normal size`() {
        val state = ReaderZoomState()
        state.applyPinch(centroidX = 500f, zoomFactor = 4f, viewportWidth = 1000f)
        state.applyPinch(centroidX = 500f, zoomFactor = 0.1f, viewportWidth = 1000f)
        assertEquals(READER_MIN_ZOOM, state.zoom, 0.001f)
    }

    @Test
    fun `the content under the fingers stays in place`() {
        val state = ReaderZoomState()
        state.applyPinch(centroidX = 600f, zoomFactor = 2f, viewportWidth = 1000f)
        // The point at x=600 must still be drawn at x=600 once magnified.
        val drawnAt = 600f * state.zoom + state.panX
        assertEquals(600f, drawnAt, 0.001f)
    }

    @Test
    fun `pan is clamped to the magnified content`() {
        val state = ReaderZoomState()
        state.applyPinch(centroidX = 500f, zoomFactor = 2f, viewportWidth = 1000f)
        state.applyPan(dx = 5000f, viewportWidth = 1000f)
        assertEquals(0f, state.panX, 0.001f)
        state.applyPan(dx = -5000f, viewportWidth = 1000f)
        assertEquals(-1000f, state.panX, 0.001f)
    }

    @Test
    fun `pan does nothing while the article is not magnified`() {
        val state = ReaderZoomState()
        state.applyPan(dx = -200f, viewportWidth = 1000f)
        assertEquals(0f, state.panX, 0.001f)
    }

    @Test
    fun `reset returns to normal size and position`() {
        val state = ReaderZoomState()
        state.applyPinch(centroidX = 600f, zoomFactor = 2f, viewportWidth = 1000f)
        state.reset()
        assertEquals(READER_MIN_ZOOM, state.zoom, 0.001f)
        assertEquals(0f, state.panX, 0.001f)
    }

    @Test
    fun `the scroll range grows with the magnification`() {
        assertEquals(0f, missingScrollRange(viewportHeight = 2000f, zoom = 1f), 0.001f)
        assertEquals(1000f, missingScrollRange(viewportHeight = 2000f, zoom = 2f), 0.001f)
        assertEquals(1200f, missingScrollRange(viewportHeight = 2000f, zoom = 2.5f), 0.001f)
        assertEquals(0f, missingScrollRange(viewportHeight = 0f, zoom = 2f), 0.001f)
    }
}

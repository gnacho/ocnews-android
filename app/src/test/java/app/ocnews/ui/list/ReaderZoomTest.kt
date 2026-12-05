package app.ocnews.ui.list

import androidx.compose.ui.geometry.Offset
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
        assertEquals(0f, missingScrollRange(2000f, 1f), 0.001f)
        assertEquals(1000f, missingScrollRange(2000f, 2f), 0.001f)
        assertEquals(1200f, missingScrollRange(2000f, 2.5f), 0.001f)
        assertEquals(1500f, missingScrollRange(2000f, 4f), 0.001f)
        assertEquals(0f, missingScrollRange(0f, 2f), 0.001f)
    }

    @Test
    fun `the pinch factor follows the fingers`() {
        val previous = listOf(Offset(500f, 1000f), Offset(580f, 1000f))
        val current = listOf(Offset(485f, 1000f), Offset(594f, 1000f))
        assertEquals(108.8f / 80f, pinchFactor(current, previous), 0.01f)
    }

    @Test
    fun `fingers that do not move give no zoom`() {
        val previous = listOf(Offset(500f, 1000f), Offset(580f, 1000f))
        assertEquals(1f, pinchFactor(previous, previous), 0.001f)
    }

    @Test
    fun `a single finger cannot zoom`() {
        val previous = listOf(Offset(500f, 1000f))
        val current = listOf(Offset(600f, 1000f))
        assertEquals(1f, pinchFactor(current, previous), 0.001f)
    }

    @Test
    fun `fingers stacked on one point give no zoom`() {
        val previous = listOf(Offset(500f, 1000f), Offset(500f, 1000f))
        val current = listOf(Offset(400f, 1000f), Offset(600f, 1000f))
        assertEquals(1f, pinchFactor(current, previous), 0.001f)
    }

    @Test
    fun `moving the fingers sideways gives a pan delta`() {
        val previous = listOf(Offset(400f, 1000f), Offset(600f, 1000f))
        val current = listOf(Offset(500f, 1000f), Offset(700f, 1000f))
        assertEquals(100f, panDeltaX(current, previous), 0.01f)
    }

    @Test
    fun `a different number of fingers gives no pan`() {
        val previous = listOf(Offset(400f, 1000f))
        val current = listOf(Offset(500f, 1000f), Offset(700f, 1000f))
        assertEquals(0f, panDeltaX(current, previous), 0.001f)
    }

    @Test
    fun `zooming keeps the line under the fingers`() {
        // Zooming in around a point below the top scrolls the list forward.
        assertEquals(600f, focalScrollDelta(1200f, 1f, 2f), 0.01f)
        assertEquals(300f, focalScrollDelta(1200f, 2f, 4f), 0.01f)
        assertEquals(-300f, focalScrollDelta(1200f, 4f, 2f), 0.01f)
        assertEquals(0f, focalScrollDelta(1200f, 2f, 2f), 0.01f)
    }
}

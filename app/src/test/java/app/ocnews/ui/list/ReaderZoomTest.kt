package app.ocnews.ui.list

import org.junit.Assert.assertEquals
import org.junit.Test

class ReaderZoomTest {

    @Test
    fun `applies the pinch factor to the current zoom`() {
        assertEquals(1.5f, clampZoom(1f, 1.5f), 0.001f)
        assertEquals(2.25f, clampZoom(1.5f, 1.5f), 0.001f)
    }

    @Test
    fun `never goes above the maximum`() {
        assertEquals(READER_MAX_ZOOM, clampZoom(2f, 3f), 0.001f)
        assertEquals(READER_MAX_ZOOM, clampZoom(READER_MAX_ZOOM, 1.2f), 0.001f)
    }

    @Test
    fun `never goes below the minimum`() {
        assertEquals(READER_MIN_ZOOM, clampZoom(1f, 0.2f), 0.001f)
        assertEquals(READER_MIN_ZOOM, clampZoom(READER_MIN_ZOOM, 0.5f), 0.001f)
    }

    @Test
    fun `ignores invalid factors`() {
        assertEquals(1.2f, clampZoom(1.2f, Float.NaN), 0.001f)
        assertEquals(1.2f, clampZoom(1.2f, 0f), 0.001f)
        assertEquals(1.2f, clampZoom(1.2f, -1f), 0.001f)
    }
}

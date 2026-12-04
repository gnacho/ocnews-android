package app.ocnews.ui.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.swipeLeft
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReaderZoomGestureTest {

    @get:Rule
    val compose = createComposeRule()

    private fun setReader(initialZoom: Float = 1f): () -> Float {
        var zoom = initialZoom
        compose.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("reader")
                    .readerPinchZoom(
                        zoom = { zoom },
                        onZoomChange = { zoom = it },
                        onPinchChange = {},
                    ),
            ) {
                Text("A paragraph long enough to read while zooming")
            }
        }
        return { zoom }
    }

    @Test
    fun pinchOutZoomsIn() {
        val zoom = setReader()
        compose.onNodeWithTag("reader").performTouchInput {
            pinch(
                start0 = center - Offset(80f, 0f),
                end0 = center - Offset(320f, 0f),
                start1 = center + Offset(80f, 0f),
                end1 = center + Offset(320f, 0f),
            )
        }
        compose.runOnIdle { assertTrue("zoom should grow, got ${zoom()}", zoom() > 1f) }
    }

    @Test
    fun zoomStopsAtTheMaximum() {
        val zoom = setReader(initialZoom = 2.4f)
        compose.onNodeWithTag("reader").performTouchInput {
            pinch(
                start0 = center - Offset(40f, 0f),
                end0 = center - Offset(400f, 0f),
                start1 = center + Offset(40f, 0f),
                end1 = center + Offset(400f, 0f),
            )
        }
        compose.runOnIdle { assertEquals(READER_MAX_ZOOM, zoom(), 0.001f) }
    }

    @Test
    fun doubleTapResetsTheZoom() {
        val zoom = setReader(initialZoom = 1.8f)
        compose.onNodeWithTag("reader").performTouchInput { doubleClick() }
        compose.runOnIdle { assertEquals(1f, zoom(), 0.001f) }
    }

    @Test
    fun oneFingerSwipeLeavesTheZoomUntouched() {
        val zoom = setReader(initialZoom = 1.4f)
        compose.onNodeWithTag("reader").performTouchInput { swipeLeft() }
        compose.runOnIdle { assertEquals(1.4f, zoom(), 0.001f) }
    }
}

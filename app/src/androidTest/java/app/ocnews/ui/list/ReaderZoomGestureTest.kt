package app.ocnews.ui.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.swipe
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

    private fun setReader(): ReaderZoomState {
        val state = ReaderZoomState()
        compose.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("reader")
                    .readerPinchZoom(
                        state = state,
                        viewportWidth = { 1000f },
                        viewportHeight = { 2000f },
                        onSwipeBlocked = {},
                        onZoomSettled = {},
                    ),
            ) {
                Text("A paragraph long enough to read while zooming")
            }
        }
        return state
    }

    @Test
    fun pinchOutMagnifiesTheArticle() {
        val state = setReader()
        compose.onNodeWithTag("reader").performTouchInput {
            pinch(
                start0 = center - Offset(80f, 0f),
                end0 = center - Offset(320f, 0f),
                start1 = center + Offset(80f, 0f),
                end1 = center + Offset(320f, 0f),
            )
        }
        compose.runOnIdle { assertTrue("zoom should grow, got ${state.zoom}", state.zoom > 1f) }
    }

    @Test
    fun zoomStopsAtTheMaximum() {
        val state = setReader()
        compose.onNodeWithTag("reader").performTouchInput {
            pinch(
                start0 = center - Offset(40f, 0f),
                end0 = center - Offset(400f, 0f),
                start1 = center + Offset(40f, 0f),
                end1 = center + Offset(400f, 0f),
            )
        }
        compose.runOnIdle { assertEquals(READER_MAX_ZOOM, state.zoom, 0.001f) }
    }

    @Test
    fun doubleTapResetsTheZoom() {
        val state = setReader()
        state.applyPinch(centroidX = 500f, zoomFactor = 1.8f, viewportWidth = 1000f)
        compose.onNodeWithTag("reader").performTouchInput { doubleClick() }
        compose.runOnIdle { assertEquals(READER_MIN_ZOOM, state.zoom, 0.001f) }
    }

    @Test
    fun pinchAnchorsVerticallyAtTheFingers() {
        val state = setReader()
        compose.onNodeWithTag("reader").performTouchInput {
            pinch(
                start0 = center - Offset(80f, 600f),
                end0 = center - Offset(320f, 600f),
                start1 = center + Offset(80f, 600f),
                end1 = center + Offset(320f, 600f),
            )
        }
        compose.runOnIdle {
            assertTrue("anchor should follow the fingers, got ${state.anchorY}", state.anchorY > 0.4f)
        }
    }

    @Test
    fun oneFingerDragPansWhileZoomed() {
        val state = setReader()
        state.applyPinch(centroidX = 500f, zoomFactor = 2f, viewportWidth = 1000f)
        val before = state.panX
        compose.onNodeWithTag("reader").performTouchInput { swipeLeft() }
        compose.runOnIdle {
            assertTrue("pan should move left, was $before and is ${state.panX}", state.panX < before)
        }
    }

    @Test
    fun oneFingerSwipeReachesTheFarEdge() {
        val state = setReader()
        state.applyPinch(centroidX = 500f, zoomFactor = 2f, viewportWidth = 1000f)
        compose.onNodeWithTag("reader").performTouchInput {
            swipe(Offset(900f, 1200f), Offset(100f, 1240f), durationMillis = 250)
        }
        compose.runOnIdle {
            assertTrue("pan should reach the content edge, is ${state.panX}", state.panX <= -999f)
        }
    }

    @Test
    fun aSidewaysDragWithSomeVerticalStillPans() {
        val state = setReader()
        state.applyPinch(centroidX = 500f, zoomFactor = 2f, viewportWidth = 1000f)
        compose.onNodeWithTag("reader").performTouchInput {
            swipe(Offset(900f, 1200f), Offset(300f, 1500f), durationMillis = 250)
        }
        compose.runOnIdle {
            assertTrue("a sideways drag should pan, is ${state.panX}", state.panX <= -999f)
        }
    }

    @Test
    fun twoFingerDragPansWithoutLifting() {
        val state = setReader()
        state.applyPinch(centroidX = 500f, zoomFactor = 2f, viewportWidth = 1000f)
        val before = state.panX
        compose.onNodeWithTag("reader").performTouchInput {
            down(0, center - Offset(100f, 0f))
            down(1, center + Offset(100f, 0f))
            moveTo(0, center + Offset(100f, 0f), 0L)
            moveTo(1, center + Offset(300f, 0f), 0L)
            up(0)
            up(1)
        }
        compose.runOnIdle {
            assertTrue("both fingers moving should pan, was $before and is ${state.panX}", state.panX > before)
        }
    }

    @Test
    fun verticalDragScrollsWhileZoomed() {
        val state = ReaderZoomState()
        val scrolled = mutableListOf<Float>()
        compose.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("reader")
                    .readerPinchZoom(
                        state = state,
                        viewportWidth = { 1000f },
                        viewportHeight = { 2000f },
                        onSwipeBlocked = {},
                        onZoomSettled = {},
                        scrollBy = { scrolled.add(it) },
                    ),
            ) {
                Text("text")
            }
        }
        state.applyPinch(centroidX = 500f, zoomFactor = 2f, viewportWidth = 1000f)
        compose.onNodeWithTag("reader").performTouchInput { swipe(Offset(500f, 1600f), Offset(520f, 600f)) }
        compose.runOnIdle {
            assertTrue("dragging up should scroll, got ${scrolled.sum()}", scrolled.sum() > 100f)
        }
    }

    @Test
    fun diagonalDragMovesBothAxes() {
        val state = ReaderZoomState()
        val scrolled = mutableListOf<Float>()
        compose.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("reader")
                    .readerPinchZoom(
                        state = state,
                        viewportWidth = { 1000f },
                        viewportHeight = { 2000f },
                        onSwipeBlocked = {},
                        onZoomSettled = {},
                        scrollBy = { scrolled.add(it) },
                    ),
            ) {
                Text("text")
            }
        }
        state.applyPinch(centroidX = 500f, zoomFactor = 2f, viewportWidth = 1000f)
        val before = state.panX
        compose.onNodeWithTag("reader").performTouchInput { swipe(Offset(900f, 1600f), Offset(300f, 600f)) }
        compose.runOnIdle {
            assertTrue("sideways part should pan, was $before and is ${state.panX}", state.panX < before)
            assertTrue("vertical part should scroll, got ${scrolled.sum()}", scrolled.sum() > 100f)
        }
    }

    @Test
    fun oneFingerSwipeLeavesTheZoomUntouched() {
        val state = setReader()
        state.applyPinch(centroidX = 500f, zoomFactor = 1.4f, viewportWidth = 1000f)
        compose.onNodeWithTag("reader").performTouchInput { swipeLeft() }
        compose.runOnIdle { assertEquals(1.4f, state.zoom, 0.001f) }
    }
}

package app.ocnews.ui.list

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import kotlin.math.abs

/** The reader is never shrunk: the pinch only magnifies. */
const val READER_MIN_ZOOM = 1f

/** Largest magnification, enough to read small print without turning into a crop. */
const val READER_MAX_ZOOM = 4f

/**
 * Ratio between the spread of the fingers now and in the previous event we
 * processed. Compose coalesces pointer events, so `previousPosition` is only a
 * fraction of the movement and [calculateZoom] ends up almost at 1 here.
 */
fun panDeltaY(current: List<Offset>, previous: List<Offset>): Float {
    if (current.isEmpty() || current.size != previous.size) return 0f
    val currentCentroid = current.reduce { a, b -> a + b } / current.size.toFloat()
    val previousCentroid = previous.reduce { a, b -> a + b } / previous.size.toFloat()
    return currentCentroid.y - previousCentroid.y
}

fun panDeltaX(current: List<Offset>, previous: List<Offset>): Float {
    if (current.isEmpty() || current.size != previous.size) return 0f
    val currentCentroid = current.reduce { a, b -> a + b } / current.size.toFloat()
    val previousCentroid = previous.reduce { a, b -> a + b } / previous.size.toFloat()
    return currentCentroid.x - previousCentroid.x
}

fun pinchFactor(current: List<Offset>, previous: List<Offset>): Float {
    if (current.size < 2 || previous.size != current.size) return 1f
    val currentCentroid = current.reduce { a, b -> a + b } / current.size.toFloat()
    val previousCentroid = previous.reduce { a, b -> a + b } / previous.size.toFloat()
    val currentSpread = current.sumOf { (it - currentCentroid).getDistance().toDouble() }.toFloat()
    val previousSpread = previous.sumOf { (it - previousCentroid).getDistance().toDouble() }.toFloat()
    if (previousSpread < 1f || currentSpread < 1f) return 1f
    return currentSpread / previousSpread
}

/**
 * Keeps the horizontal pan inside the magnified content. With the scale origin
 * at the left edge, the content can move between fully left and fully right.
 */
/**
 * How far the list has to scroll so the content under [centroidY] stays there
 * while the scale changes from [zoomBefore] to [zoomAfter], given a scale origin
 * at the top of the viewport.
 */
fun focalScrollDelta(centroidY: Float, zoomBefore: Float, zoomAfter: Float): Float =
    if (zoomBefore <= 0f || zoomAfter <= 0f) 0f
    else centroidY * (1f / zoomBefore - 1f / zoomAfter)

fun clampPanX(panX: Float, zoom: Float, viewportWidth: Float): Float {
    if (viewportWidth <= 0f) return 0f
    val overflow = viewportWidth * (zoom - READER_MIN_ZOOM)
    return panX.coerceIn(-overflow, 0f)
}

/**
 * Space the list needs after the article, once magnified, so the end of it can be
 * scrolled into view: the layer scales what the list draws, and only a window of
 * the drawn viewport stays visible.
 */
fun missingScrollRange(viewportHeight: Float, zoom: Float): Float =
    if (viewportHeight <= 0f || zoom <= READER_MIN_ZOOM) 0f
    else viewportHeight * (1f - 1f / zoom)

/**
 * Magnification of one article, applied as a layer transform so the pinch is
 * drawn by the GPU instead of relaying out the text on every frame.
 */
@Stable
class ReaderZoomState {
    var zoom by mutableFloatStateOf(READER_MIN_ZOOM)
        private set

    var panX by mutableFloatStateOf(0f)
        private set

    val isZoomed: Boolean
        get() = zoom > READER_MIN_ZOOM + 0.001f

    /**
     * Scales around [centroidX], so the line under the fingers stays in place,
     * and clamps the horizontal pan to the new content bounds.
     */
    fun applyPinch(centroidX: Float, zoomFactor: Float, viewportWidth: Float) {
        if (!zoomFactor.isFinite() || zoomFactor <= 0f) return
        val next = (zoom * zoomFactor).coerceIn(READER_MIN_ZOOM, READER_MAX_ZOOM)
        if (next == zoom) return
        val focusContentX = (centroidX - panX) / zoom
        zoom = next
        panX = clampPanX(centroidX - focusContentX * next, next, viewportWidth)
    }

    fun applyPan(dx: Float, viewportWidth: Float) {
        if (!isZoomed) return
        panX = clampPanX(panX + dx, zoom, viewportWidth)
    }

    /** Used by the fling animation. */
    fun setPanX(value: Float, viewportWidth: Float) {
        panX = clampPanX(value, zoom, viewportWidth)
    }

    fun reset() {
        zoom = READER_MIN_ZOOM
        panX = 0f
    }
}

/**
 * Two finger pinch and horizontal pan for the reader. The pointers are consumed
 * in the initial pass, so the list keeps scrolling vertically but a pinch never
 * becomes a scroll or a page swipe. [onSwipeBlocked] freezes the pager while the
 * article is magnified, since a horizontal drag is then a pan.
 *
 * The callbacks read and write state, so they stay valid across recompositions
 * even though the gesture block is installed once.
 */
fun Modifier.readerPinchZoom(
    state: ReaderZoomState,
    viewportWidth: () -> Float,
    viewportHeight: () -> Float,
    onSwipeBlocked: (Boolean) -> Unit,
    onZoomSettled: (Float) -> Unit,
    onGestureStart: () -> Unit = {},
    onFling: (Float) -> Unit = {},
    scrollBy: (Float) -> Unit = {},
    onVerticalFling: (Float) -> Unit = {},
): Modifier = this
    .pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            onGestureStart()
            var pinching = false
            var panning = false
            // Compose coalesces pointer events, so previousPosition only carries a
            // fraction of the movement. Every delta is measured against the last
            // event we processed.
            var lastPositions: List<Offset>? = null
            val velocity = VelocityTracker()
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val down = event.changes.filter { it.pressed }
                val positions = down.map { it.position }
                if (positions.isEmpty()) break
                down.firstOrNull()?.let { velocity.addPosition(it.uptimeMillis, it.position) }
                val previous = lastPositions
                lastPositions = positions
                val samePointers = previous != null && previous.size == positions.size

                if (positions.size >= 2) {
                    val centroid = event.calculateCentroid(useCurrent = true)
                    pinching = true
                    if (samePointers) {
                        val zoomBefore = state.zoom
                        state.applyPinch(
                            centroidX = centroid.x,
                            zoomFactor = pinchFactor(positions, previous),
                            viewportWidth = viewportWidth(),
                        )
                        // The layer scales from the top, so keeping the line under
                        // the fingers means moving the list by hand.
                        if (state.zoom != zoomBefore) {
                            scrollBy(focalScrollDelta(centroid.y, zoomBefore, state.zoom))
                        }
                    }
                }
                if (state.isZoomed && samePointers) {
                    // Free pan in both axes, without lifting the fingers. The
                    // vertical part is a scroll, so the list keeps composing and
                    // the article follows the fingers one to one.
                    state.applyPan(panDeltaX(positions, previous), viewportWidth())
                    scrollBy(-panDeltaY(positions, previous) / state.zoom)
                    panning = true
                }
                if (panning || positions.size >= 2) {
                    event.changes.forEach { it.consume() }
                }
            }
            if (pinching) {
                onSwipeBlocked(state.isZoomed)
                onZoomSettled(state.zoom)
            }
            if (panning) {
                val velocityPx = velocity.calculateVelocity()
                onFling(velocityPx.x)
                onVerticalFling(-velocityPx.y / state.zoom)
            }
        }
    }
    .pointerInput(Unit) {
        detectTapGestures(
            onDoubleTap = {
                state.reset()
                onSwipeBlocked(false)
                onZoomSettled(state.zoom)
            },
        )
    }

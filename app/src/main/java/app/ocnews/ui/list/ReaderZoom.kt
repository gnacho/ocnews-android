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
fun clampPanX(panX: Float, zoom: Float, viewportWidth: Float): Float {
    if (viewportWidth <= 0f) return 0f
    val overflow = viewportWidth * (zoom - READER_MIN_ZOOM)
    return panX.coerceIn(-overflow, 0f)
}

/**
 * Space the list needs before the article, once magnified, so the beginning of
 * it can still be scrolled into view. The layer scales what the list draws, and
 * only a window of the drawn viewport stays visible around the pinch point.
 */
fun missingScrollRangeBefore(viewportHeight: Float, zoom: Float, anchorY: Float): Float =
    if (viewportHeight <= 0f || zoom < READER_MIN_ZOOM) 0f
    else viewportHeight * anchorY.coerceIn(0f, 1f) * (1f - 1f / zoom)

/** Same as [missingScrollRangeBefore], for the end of the article. */
fun missingScrollRangeAfter(viewportHeight: Float, zoom: Float, anchorY: Float): Float =
    if (viewportHeight <= 0f || zoom < READER_MIN_ZOOM) 0f
    else viewportHeight * (1f - anchorY.coerceIn(0f, 1f)) * (1f - 1f / zoom)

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

    /** Vertical point of the pinch, as a fraction of the viewport height. */
    var anchorY by mutableFloatStateOf(0f)
        private set

    val isZoomed: Boolean
        get() = zoom > READER_MIN_ZOOM + 0.001f

    /**
     * Fixes the vertical anchor at the fingers while the article is at normal
     * size. Once it is magnified the anchor stays, so a second pinch does not
     * make the content jump.
     */
    fun beginPinch(centroidY: Float, viewportHeight: Float) {
        if (isZoomed || viewportHeight <= 0f) return
        anchorY = (centroidY / viewportHeight).coerceIn(0f, 1f)
    }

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
        anchorY = 0f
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
): Modifier = this
    .pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            onGestureStart()
            var pinching = false
            // One finger pans a magnified article, but only once the drag is
            // clearly horizontal, so vertical scrolling keeps working.
            // The axis is decided once per gesture: a sideways drag must never
            // become a scroll, and a vertical one must never pan.
            var panning = false
            var vertical = false
            var dragX = 0f
            var dragY = 0f
            // Compose coalesces pointer events, so previousPosition is only a
            // fraction of the movement. Every delta is measured against the last
            // event we processed instead.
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

                if (positions.size >= 2) {
                    val centroid = event.calculateCentroid(useCurrent = true)
                    // Compose leaves a pointer out of the centroid until it has
                    // moved, so the anchor is refreshed until the scale changes.
                    state.beginPinch(centroid.y, viewportHeight())
                    if (!pinching) {
                        pinching = true
                        onSwipeBlocked(true)
                    }
                    if (previous != null && previous.size == positions.size) {
                        state.applyPinch(
                            centroidX = centroid.x,
                            zoomFactor = pinchFactor(positions, previous),
                            viewportWidth = viewportWidth(),
                        )
                        // Moving both fingers sideways pans without lifting them.
                        state.applyPan(panDeltaX(positions, previous), viewportWidth())
                    }
                    event.changes.forEach { it.consume() }
                } else if (state.isZoomed && previous != null && previous.size == 1) {
                    val dx = positions[0].x - previous[0].x
                    val dy = positions[0].y - previous[0].y
                    if (!panning && !vertical) {
                        dragX += dx
                        dragY += dy
                        if (abs(dragX) > viewConfiguration.touchSlop || abs(dragY) > viewConfiguration.touchSlop) {
                            if (abs(dragX) > abs(dragY)) {
                                panning = true
                                // Keep the movement made before the slop was crossed.
                                state.applyPan(dragX, viewportWidth())
                                dragX = 0f
                                down.first().consume()
                            } else {
                                vertical = true
                            }
                        }
                    } else if (panning) {
                        state.applyPan(dx, viewportWidth())
                        down.first().consume()
                    }
                }
            }
            if (pinching) {
                onSwipeBlocked(state.isZoomed)
                onZoomSettled(state.zoom)
            }
            if (panning) onFling(velocity.calculateVelocity().x)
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

package app.ocnews.ui.list

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/** The reader is never shrunk: the pinch only magnifies. */
const val READER_MIN_ZOOM = 1f

/** Largest magnification, enough to read small print without turning into a crop. */
const val READER_MAX_ZOOM = 2.5f

/**
 * Keeps the horizontal pan inside the magnified content. With the scale origin
 * at the left edge, the content can move between fully left and fully right.
 */
/**
 * Height that the list must add at the end, once magnified, so the end of the
 * article can still be scrolled into view: the layer scales what the list draws,
 * and only part of the drawn viewport stays visible.
 */
fun missingScrollRange(viewportHeight: Float, zoom: Float): Float =
    if (viewportHeight <= 0f || zoom <= READER_MIN_ZOOM) 0f
    else viewportHeight * (1f - 1f / zoom)

fun clampPanX(panX: Float, zoom: Float, viewportWidth: Float): Float {
    if (viewportWidth <= 0f) return 0f
    val overflow = viewportWidth * (zoom - READER_MIN_ZOOM)
    return panX.coerceIn(-overflow, 0f)
}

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
    onSwipeBlocked: (Boolean) -> Unit,
    onZoomSettled: (Float) -> Unit,
): Modifier = this
    .pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            var pinching = false
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val pressed = event.changes.count { it.pressed }
                if (pressed == 0) break
                if (pressed >= 2) {
                    state.applyPinch(
                        centroidX = event.calculateCentroid(useCurrent = true).x,
                        zoomFactor = event.calculateZoom(),
                        viewportWidth = viewportWidth(),
                    )
                    state.applyPan(event.calculatePan().x, viewportWidth())
                    if (!pinching) {
                        pinching = true
                        onSwipeBlocked(true)
                    }
                    event.changes.forEach { it.consume() }
                }
            }
            if (pinching) {
                onSwipeBlocked(state.isZoomed)
                onZoomSettled(state.zoom)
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

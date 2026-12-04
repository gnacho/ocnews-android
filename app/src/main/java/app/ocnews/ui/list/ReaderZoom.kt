package app.ocnews.ui.list

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/** Smallest factor the reader can be zoomed out to. */
const val READER_MIN_ZOOM = 0.8f

/** Largest factor the reader can be zoomed in to. */
const val READER_MAX_ZOOM = 2.5f

/**
 * Applies a pinch factor to the current zoom, keeping the result inside the
 * readable range. A non finite or negative factor leaves the zoom untouched.
 */
fun clampZoom(current: Float, factor: Float): Float {
    if (!factor.isFinite() || factor <= 0f) return current
    return (current * factor).coerceIn(READER_MIN_ZOOM, READER_MAX_ZOOM)
}

/**
 * Two finger pinch to zoom the reader. The pointers are consumed in the initial
 * pass, before the list scroll and the pager see them, and [onPinchChange] lets
 * the caller freeze the page swipe while a pinch is in progress.
 *
 * The callbacks read and write state, so they stay valid across recompositions
 * even though the gesture block is only installed once.
 */
fun Modifier.readerPinchZoom(
    zoom: () -> Float,
    onZoomChange: (Float) -> Unit,
    onPinchChange: (Boolean) -> Unit,
): Modifier = this
    .pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            var pinchActive = false
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val pressed = event.changes.count { it.pressed }
                if (pressed == 0) break
                if (pressed >= 2) {
                    val factor = event.calculateZoom()
                    if (factor != 1f) onZoomChange(clampZoom(zoom(), factor))
                    if (!pinchActive) {
                        pinchActive = true
                        onPinchChange(true)
                    }
                    event.changes.forEach { it.consume() }
                }
            }
            if (pinchActive) onPinchChange(false)
        }
    }
    .pointerInput(Unit) {
        detectTapGestures(onDoubleTap = { onZoomChange(1f) })
    }

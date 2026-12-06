package app.ocnews.ui.list

/**
 * Whether a drag of [dx] by [dy] should hand the gesture over to the pager.
 *
 * The reader must be predictable:
 * - a tap (no movement) is never a drag
 * - a mostly vertical drag belongs to the article: it scrolls
 * - a mostly horizontal drag past the touch slop changes article
 */
fun shouldPage(dx: Float, dy: Float, slop: Float): Boolean {
    val horizontal = kotlin.math.abs(dx)
    val vertical = kotlin.math.abs(dy)
    if (horizontal <= slop && vertical <= slop) return false
    return horizontal > vertical
}

/**
 * Zoom the pager must apply to the next article. The zoom belongs to the reader,
 * not to the WebView, so a change of article keeps the magnification the user
 * had instead of resetting it.
 */
fun carriedZoom(current: Float, min: Float = 1f, max: Float = 4f): Float =
    current.coerceIn(min, max)

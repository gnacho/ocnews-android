package app.ocnews.ui.list

/**
 * Rules for handing a drag from the article to the pager. They are pure so they
 * can be tested without a device: the reader has broken here more than once.
 */

/** Which way a movement of (dx, dy) is going once the touch slop is crossed. */
enum class DragAxis { NONE, HORIZONTAL, VERTICAL }

/**
 * Axis of a movement relative to the point where the finger went down.
 *
 * - below the touch slop nothing has been decided yet: a tap stays [DragAxis.NONE]
 *   and must never change article
 * - otherwise the bigger component wins, so a vertical scroll is never a page
 */
fun dragAxis(dx: Float, dy: Float, slop: Float): DragAxis {
    val horizontal = kotlin.math.abs(dx)
    val vertical = kotlin.math.abs(dy)
    if (horizontal <= slop && vertical <= slop) return DragAxis.NONE
    return if (horizontal > vertical) DragAxis.HORIZONTAL else DragAxis.VERTICAL
}

/**
 * Whether the pager should receive the gesture.
 *
 * The article keeps it while it is magnified and still has somewhere to go
 * sideways. Otherwise, and only for a horizontal drag, the pager changes article.
 */
fun pagerShouldTake(
    axis: DragAxis,
    scale: Float,
    canScrollLeft: Boolean,
    canScrollRight: Boolean,
): Boolean {
    if (axis != DragAxis.HORIZONTAL) return false
    val magnified = scale > 1.01f
    if (!magnified) return true
    return !canScrollLeft && !canScrollRight
}

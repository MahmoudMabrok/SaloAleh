package tools.mo3ta.salo.ui.quran

/** Width fraction (each side) that responds to tap-to-turn; center stays interactive. */
const val MUSHAF_TAP_EDGE_FRACTION = 0.30f

enum class MushafTapTurnAction {
    /** Physical left edge — advance to the next mushaf page. */
    Next,

    /** Physical right edge — go to the previous mushaf page. */
    Previous,

    /** Center band — no page turn. */
    Ignore,
}

/**
 * Maps a tap to a page-turn action using **physical** screen X (not layout direction).
 * Left ~30% → [MushafTapTurnAction.Next]; right ~30% → [MushafTapTurnAction.Previous].
 */
fun mushafTapTurnAction(
    xPx: Float,
    widthPx: Float,
    edgeFraction: Float = MUSHAF_TAP_EDGE_FRACTION,
): MushafTapTurnAction {
    require(widthPx > 0f) { "widthPx must be positive" }
    require(edgeFraction in 0f..0.5f) { "edgeFraction must be in [0, 0.5]" }
    val edge = widthPx * edgeFraction
    return when {
        xPx < edge -> MushafTapTurnAction.Next
        xPx > widthPx - edge -> MushafTapTurnAction.Previous
        else -> MushafTapTurnAction.Ignore
    }
}
package tools.mo3ta.salo.domain

import kotlin.math.abs

/**
 * Rank movement since last visit. Lower rank number is better.
 * [delta] = previous rank − current rank (positive = rose, negative = dropped).
 */
object RankMovement {

    enum class Direction {
        Rose,
        Dropped,
        Unchanged,
    }

    fun delta(oldRank: Int, newRank: Int): Int = oldRank - newRank

    fun direction(oldRank: Int, newRank: Int): Direction =
        when {
            delta(oldRank, newRank) > 0 -> Direction.Rose
            delta(oldRank, newRank) < 0 -> Direction.Dropped
            else -> Direction.Unchanged
        }

    fun positionsMoved(oldRank: Int, newRank: Int): Int = abs(delta(oldRank, newRank))

    /**
     * Old rank at the RTL line start (right), new rank at the end (left), with LTR isolates on numbers.
     */
    fun rankTransitionLabel(oldRank: Int, newRank: Int): String {
        val lri = "\u2066"
        val pdi = "\u2069"
        return "${lri}#$oldRank$pdi ← ${lri}#$newRank$pdi"
    }

    data class Snapshot(
        val oldRank: Int,
        val newRank: Int,
        val delta: Int,
        val direction: Direction,
        val positions: Int,
    ) {
        val shouldShow: Boolean get() = direction != Direction.Unchanged && positions > 0
    }

    fun snapshot(oldRank: Int, newRank: Int): Snapshot {
        val d = delta(oldRank, newRank)
        return Snapshot(
            oldRank = oldRank,
            newRank = newRank,
            delta = d,
            direction = direction(oldRank, newRank),
            positions = abs(d),
        )
    }
}
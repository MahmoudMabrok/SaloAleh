package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class RankMovementTest {

    @Test
    fun delta_oldMinusNew_positiveWhenRose() {
        assertEquals(2, RankMovement.delta(oldRank = 15, newRank = 13))
    }

    @Test
    fun delta_oldMinusNew_negativeWhenDropped() {
        assertEquals(-2, RankMovement.delta(oldRank = 15, newRank = 17))
    }

    @Test
    fun delta_zeroWhenUnchanged() {
        assertEquals(0, RankMovement.delta(10, 10))
    }

    @Test
    fun direction_fromFifteenToSeventeen_isDropped() {
        assertEquals(
            RankMovement.Direction.Dropped,
            RankMovement.direction(oldRank = 15, newRank = 17),
        )
    }

    @Test
    fun direction_fromSeventeenToFifteen_isRose() {
        assertEquals(
            RankMovement.Direction.Rose,
            RankMovement.direction(oldRank = 17, newRank = 15),
        )
    }

    @Test
    fun positionsMoved_isAbsoluteDelta() {
        assertEquals(2, RankMovement.positionsMoved(15, 17))
        assertEquals(2, RankMovement.positionsMoved(17, 15))
    }

    @Test
    fun rankTransitionLabel_usesLeftArrowAndIsolates() {
        val label = RankMovement.rankTransitionLabel(oldRank = 15, newRank = 17)
        assertEquals("\u2066#15\u2069 ← \u2066#17\u2069", label)
    }

    @Test
    fun snapshot_shouldNotShowWhenUnchanged() {
        val snap = RankMovement.snapshot(5, 5)
        assertEquals(RankMovement.Direction.Unchanged, snap.direction)
        assertEquals(false, snap.shouldShow)
    }

    @Test
    fun snapshot_reportsDropFromFifteenToSeventeen() {
        val snap = RankMovement.snapshot(15, 17)
        assertEquals(-2, snap.delta)
        assertEquals(RankMovement.Direction.Dropped, snap.direction)
        assertEquals(2, snap.positions)
        assertEquals(true, snap.shouldShow)
    }
}
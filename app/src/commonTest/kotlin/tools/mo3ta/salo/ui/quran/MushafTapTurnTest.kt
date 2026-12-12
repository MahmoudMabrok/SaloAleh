package tools.mo3ta.salo.ui.quran

import kotlin.test.Test
import kotlin.test.assertEquals

class MushafTapTurnTest {

    @Test
    fun physicalLeftIsNext() {
        assertEquals(MushafTapTurnAction.Next, mushafTapTurnAction(10f, 400f))
        assertEquals(MushafTapTurnAction.Next, mushafTapTurnAction(119f, 400f))
    }

    @Test
    fun physicalRightIsPrevious() {
        assertEquals(MushafTapTurnAction.Previous, mushafTapTurnAction(281f, 400f))
        assertEquals(MushafTapTurnAction.Previous, mushafTapTurnAction(390f, 400f))
    }

    @Test
    fun centerIgnores() {
        assertEquals(MushafTapTurnAction.Ignore, mushafTapTurnAction(200f, 400f))
        assertEquals(MushafTapTurnAction.Ignore, mushafTapTurnAction(150f, 400f))
        assertEquals(MushafTapTurnAction.Ignore, mushafTapTurnAction(250f, 400f))
    }

    @Test
    fun boundariesAtThirtyPercent() {
        val w = 1000f
        val edge = w * MUSHAF_TAP_EDGE_FRACTION
        assertEquals(MushafTapTurnAction.Next, mushafTapTurnAction(edge - 0.01f, w))
        assertEquals(MushafTapTurnAction.Ignore, mushafTapTurnAction(edge + 0.01f, w))
        assertEquals(MushafTapTurnAction.Previous, mushafTapTurnAction(w - edge + 0.01f, w))
        assertEquals(MushafTapTurnAction.Ignore, mushafTapTurnAction(w - edge - 0.01f, w))
    }
}
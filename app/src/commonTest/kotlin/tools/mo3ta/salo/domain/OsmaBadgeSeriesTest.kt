package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OsmaBadgeSeriesTest {

    @Test
    fun buildOsmaCardCells_producesFifteenCardsInFullRows() {
        val states = OSMA_BADGE_CATALOG.map { def ->
            OsmaBadgeState(
                definition = def,
                unlocked = false,
                unlockedAt = null,
                progress = 0L,
                target = 1L,
            )
        }
        val cells = buildOsmaCardCells(states)
        assertEquals(15, cells.size)
        assertEquals(0, cells.size % 3)
    }

    @Test
    fun series_completedTiers_followsUnlockFlags() {
        val states = OSMA_BADGE_CATALOG.map { def ->
            val unlocked = def.id == OsmaBadgeId.STREAK_SALAWAT_7 || def.id == OsmaBadgeId.STREAK_SALAWAT_30
            OsmaBadgeState(def, unlocked = unlocked, unlockedAt = null, progress = 30, target = 30)
        }
        val streak = buildOsmaCardCells(states).filterIsInstance<OsmaDisplayCell.Series>().first()
        assertEquals(2, streak.state.completedTiers)
        assertTrue(streak.state.anyUnlocked)
        assertEquals(100L, streak.state.nextThreshold)
    }
}
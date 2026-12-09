package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OsmaBadgeEvaluatorTest {

    @Test
    fun streak_7_unlocks_when_best_streak_reaches_7() {
        val def = OSMA_BADGE_CATALOG.first { it.id == OsmaBadgeId.STREAK_SALAWAT_7 }
        val signals = OsmaBadgeSignals(bestSalawatStreak = 7)
        assertTrue(OsmaBadgeEvaluator.isUnlocked(def, signals))
        assertEquals(7, OsmaBadgeEvaluator.progressFor(def, signals))
    }

    @Test
    fun lifetime_1k_requires_1000_salawat() {
        val def = OSMA_BADGE_CATALOG.first { it.id == OsmaBadgeId.LIFETIME_SALAWAT_1K }
        assertFalse(OsmaBadgeEvaluator.isUnlocked(def, OsmaBadgeSignals(lifetimeSalawat = 999)))
        assertTrue(OsmaBadgeEvaluator.isUnlocked(def, OsmaBadgeSignals(lifetimeSalawat = 1_000)))
    }

    @Test
    fun friday_badge_unlocks_at_1000_on_friday_peak() {
        val def = OSMA_BADGE_CATALOG.first { it.id == OsmaBadgeId.FRIDAY_SALAWAT_1000 }
        assertTrue(OsmaBadgeEvaluator.isUnlocked(def, OsmaBadgeSignals(bestFridaySalawat = 1000)))
    }

    @Test
    fun challenge_win_days_uses_per_challenge_counts() {
        val def = OSMA_BADGE_CATALOG.first { it.id == OsmaBadgeId.CH_DHIKR_30 }
        val signals = OsmaBadgeSignals(challengeWinDays = mapOf(ChallengeType.DHIKR to 30))
        assertTrue(OsmaBadgeEvaluator.isUnlocked(def, signals))
    }

    @Test
    fun newlyUnlocked_skips_already_stored_ids() {
        val signals = OsmaBadgeSignals(bestSalawatStreak = 30, lifetimeSalawat = 10_000)
        val fresh = OsmaBadgeEvaluator.newlyUnlocked(
            signals,
            alreadyUnlocked = setOf(OsmaBadgeId.STREAK_SALAWAT_7),
            today = LocalDate(2026, 5, 1),
        )
        assertFalse(fresh.any { it.id == OsmaBadgeId.STREAK_SALAWAT_7 })
        assertTrue(fresh.any { it.id == OsmaBadgeId.STREAK_SALAWAT_30 })
    }

    @Test
    fun podium_top3_counts_rank_achievements_up_to_three() {
        val def = OSMA_BADGE_CATALOG.first { it.id == OsmaBadgeId.PODIUM_TOP3_ONCE }
        assertFalse(OsmaBadgeEvaluator.isUnlocked(def, OsmaBadgeSignals(podiumTop3Finishes = 0)))
        assertTrue(OsmaBadgeEvaluator.isUnlocked(def, OsmaBadgeSignals(podiumTop3Finishes = 1)))
    }
}
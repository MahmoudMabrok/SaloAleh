package tools.mo3ta.salo.data.engagement

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import tools.mo3ta.salo.presentation.ChallengesOverallTotals
import tools.mo3ta.salo.presentation.ChallengesTotals

class ChallengesHubCommunityCacheTest {

    @Test
    fun todayCacheIsScopedByDateKey() {
        val cache = ChallengesHubCommunityCache(MapSettings())
        cache.saveToday(
            "2026-12-09",
            ChallengesTotals(dhikr = 42),
        )
        assertEquals(42, cache.loadToday("2026-12-09")?.dhikr)
        assertNull(cache.loadToday("2026-12-10"))
    }

    @Test
    fun overallCacheSurvivesAcrossDays() {
        val cache = ChallengesHubCommunityCache(MapSettings())
        cache.saveOverall(ChallengesOverallTotals(dhikr = 99_000))
        assertEquals(99_000, cache.loadOverall()?.dhikr)
    }
}
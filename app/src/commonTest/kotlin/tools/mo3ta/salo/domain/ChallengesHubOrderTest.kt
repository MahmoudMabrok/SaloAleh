package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class ChallengesHubOrderTest {

    @Test
    fun merge_empty_saved_returns_default() {
        assertEquals(ChallengesHubOrderIds.defaultOrder, mergeChallengeHubOrder(emptyList()))
    }

    @Test
    fun merge_drops_removed_unknown_ids() {
        val saved = listOf("ghost", ChallengeType.DHIKR.id, "old_challenge")
        val merged = mergeChallengeHubOrder(saved)
        assertEquals(ChallengeType.DHIKR.id, merged.first())
        assertEquals("ghost" in merged, false)
        assertEquals("old_challenge" in merged, false)
        assertEquals(ChallengesHubOrderIds.defaultOrder.size, merged.size)
    }

    @Test
    fun merge_appends_missing_ids_in_default_order_at_end() {
        val saved = listOf(
            ChallengeType.ISTIGHFAR.id,
            ChallengesHubOrderIds.QURAN,
            ChallengeType.GHARS.id,
        )
        val merged = mergeChallengeHubOrder(saved)
        assertEquals(
            listOf(
                ChallengeType.ISTIGHFAR.id,
                ChallengesHubOrderIds.QURAN,
                ChallengeType.GHARS.id,
            ),
            merged.take(3),
        )
        val tail = merged.drop(3)
        assertEquals(
            ChallengesHubOrderIds.defaultOrder.filter { it !in saved.toSet() },
            tail,
        )
    }

    @Test
    fun merge_preserves_saved_relative_order() {
        val saved = ChallengesHubOrderIds.defaultOrder.reversed()
        assertEquals(saved, mergeChallengeHubOrder(saved))
    }

    @Test
    fun sortByHubOrder_respects_section_partitions() {
        val order = listOf(
            ChallengeType.DHIKR.id,
            ChallengeType.GHARS.id,
            ChallengeType.ZABAD.id,
        )
        val tasbih = listOf(
            ChallengeType.ZABAD.id,
            ChallengeType.GHARS.id,
            ChallengeType.BAQIYAT.id,
        )
        assertEquals(
            listOf(ChallengeType.GHARS.id, ChallengeType.ZABAD.id, ChallengeType.BAQIYAT.id),
            sortByHubOrder(order, tasbih),
        )
    }
}
package tools.mo3ta.salo.domain.rajab

import kotlin.test.Test
import kotlin.test.assertEquals

class RajabFinisherSummaryTest {

    @Test
    fun compactNames_showsTwoWithFlags() {
        val line = RajabFinisherSummary.compactNames(
            listOf(
                RajabFinisher("محمود", "EG"),
                RajabFinisher("أحمد", "SA"),
            ),
        ) { if (it == "EG") "🇪🇬" else "🇸🇦" }
        assertEquals("محمود 🇪🇬، أحمد 🇸🇦", line)
    }

    @Test
    fun othersCount_afterCompactCap() {
        val list = (1..25).map { RajabFinisher("n$it", "EG") }
        assertEquals(23, RajabFinisherSummary.othersCount(list))
    }
}
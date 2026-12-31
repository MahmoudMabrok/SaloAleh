package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QuranMushafPageMilestonesTest {

    @Test
    fun thresholdsAreExactOnly() {
        for (threshold in QuranMushafPageMilestones.THRESHOLDS) {
            assertTrue(QuranMushafPageMilestones.isExactThreshold(threshold))
        }
        assertFalse(QuranMushafPageMilestones.isExactThreshold(4))
        assertFalse(QuranMushafPageMilestones.isExactThreshold(21))
    }
}
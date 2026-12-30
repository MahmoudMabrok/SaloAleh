package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class ChallengeFreezeDisplayTest {

    @Test
    fun pillPhraseCoversZeroThroughMany() {
        assertEquals(ChallengeFreezePillPhrase.ZERO, challengeFreezePillPhrase(-1))
        assertEquals(ChallengeFreezePillPhrase.ZERO, challengeFreezePillPhrase(0))
        assertEquals(ChallengeFreezePillPhrase.ONE, challengeFreezePillPhrase(1))
        assertEquals(ChallengeFreezePillPhrase.TWO, challengeFreezePillPhrase(2))
        assertEquals(ChallengeFreezePillPhrase.MANY, challengeFreezePillPhrase(3))
        assertEquals(ChallengeFreezePillPhrase.MANY, challengeFreezePillPhrase(99))
    }

    @Test
    fun visibleSnowflakesMatchRemainingUpToMaxFreezeWindow() {
        assertEquals(0 to null, hubFreezePillVisibleSnowflakes(0))
        assertEquals(1 to null, hubFreezePillVisibleSnowflakes(1))
        assertEquals(2 to null, hubFreezePillVisibleSnowflakes(2))
        assertEquals(3 to null, hubFreezePillVisibleSnowflakes(STREAK_FREEZE_MAX_DAYS))
    }

    @Test
    fun visibleSnowflakesCapWithOverflowSuffix() {
        val remaining = HUB_FREEZE_PILL_MAX_VISIBLE_SNOWFLAKES + 2
        assertEquals(HUB_FREEZE_PILL_MAX_VISIBLE_SNOWFLAKES to 2, hubFreezePillVisibleSnowflakes(remaining))
    }
}
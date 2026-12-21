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
}
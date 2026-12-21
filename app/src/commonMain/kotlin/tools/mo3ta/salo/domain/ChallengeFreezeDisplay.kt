package tools.mo3ta.salo.domain

/** Maps remaining streak-freeze days to the string-resource variant used on challenge hub cards. */
enum class ChallengeFreezePillPhrase {
    ZERO,
    ONE,
    TWO,
    MANY,
}

fun challengeFreezePillPhrase(remaining: Int): ChallengeFreezePillPhrase = when (remaining.coerceAtLeast(0)) {
    0 -> ChallengeFreezePillPhrase.ZERO
    1 -> ChallengeFreezePillPhrase.ONE
    2 -> ChallengeFreezePillPhrase.TWO
    else -> ChallengeFreezePillPhrase.MANY
}
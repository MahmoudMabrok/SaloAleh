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

/** Max snowflakes drawn in the hub freeze chip before appending a +N overflow suffix. */
const val HUB_FREEZE_PILL_MAX_VISIBLE_SNOWFLAKES = 5

/** @return icons to draw and optional overflow count for a +N suffix when above [HUB_FREEZE_PILL_MAX_VISIBLE_SNOWFLAKES]. */
fun hubFreezePillVisibleSnowflakes(remaining: Int): Pair<Int, Int?> {
    val days = remaining.coerceAtLeast(0)
    if (days == 0) return 0 to null
    if (days <= HUB_FREEZE_PILL_MAX_VISIBLE_SNOWFLAKES) return days to null
    val overflow = days - HUB_FREEZE_PILL_MAX_VISIBLE_SNOWFLAKES
    return HUB_FREEZE_PILL_MAX_VISIBLE_SNOWFLAKES to overflow
}
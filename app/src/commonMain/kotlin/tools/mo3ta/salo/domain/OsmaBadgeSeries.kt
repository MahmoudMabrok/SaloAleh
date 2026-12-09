package tools.mo3ta.salo.domain

import org.jetbrains.compose.resources.StringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.osma_series_albaqara_title
import tools.mo3ta.salo.generated.resources.osma_series_khatma_title
import tools.mo3ta.salo.generated.resources.osma_series_lifetime_title
import tools.mo3ta.salo.generated.resources.osma_series_streak_title

/** One UI card grouping several tier thresholds (unlock logic stays per [OsmaBadgeId]). */
data class OsmaBadgeSeriesState(
    val key: String,
    val emoji: String,
    val section: OsmaBadgeSection,
    val titleRes: StringResource,
    val titleArgs: List<Any> = emptyList(),
    val tierThresholds: List<Long>,
    val tierBadgeIds: List<OsmaBadgeId>,
    val memberStates: List<OsmaBadgeState>,
    val progress: Long,
    val challenge: ChallengeType? = null,
) {
    val tierCount: Int get() = tierThresholds.size
    val completedTiers: Int get() = tierBadgeIds.count { id -> memberStates.any { it.definition.id == id && it.unlocked } }
    val allComplete: Boolean get() = completedTiers >= tierCount
    val anyUnlocked: Boolean get() = completedTiers > 0
    val previousThreshold: Long
        get() = if (completedTiers <= 0) 0L else tierThresholds[completedTiers - 1]
    val nextThreshold: Long? get() = tierThresholds.getOrNull(completedTiers)
    val currentTierThreshold: Long?
        get() = when {
            allComplete -> tierThresholds.lastOrNull()
            completedTiers > 0 -> tierThresholds[completedTiers - 1]
            else -> null
        }
}

sealed class OsmaDisplayCell {
    data class Series(val state: OsmaBadgeSeriesState) : OsmaDisplayCell()
    data class Single(val state: OsmaBadgeState) : OsmaDisplayCell()
}

private val STREAK_TIERS = listOf(7L, 30L, 100L, 365L)
private val LIFETIME_TIERS = listOf(1_000L, 10_000L, 100_000L, 1_000_000L)
private val KHATMA_TIERS = listOf(1L, 5L)
private val ALBAQARA_TIERS = listOf(48L, 200L, 500L)
private val CHALLENGE_TIERS = listOf(7L, 30L, 100L)

/**
 * Flat unlock states → 15 grid cards in rows of three (no lone card on its own row).
 * Order: streak, lifetime, friday, podium | khatma, albaqara + first challenge? 
 * Actually: 3+3+9 = 15 → row1 streak,lifetime,friday | row2 podium,khatma,albaqara | rows 3–5 challenges.
 */
fun buildOsmaCardCells(states: List<OsmaBadgeState>): List<OsmaDisplayCell> {
    val byId = states.associateBy { it.definition.id }

    fun pick(ids: List<OsmaBadgeId>): List<OsmaBadgeState> = ids.mapNotNull { byId[it] }
    fun progressOf(members: List<OsmaBadgeState>): Long = members.firstOrNull()?.progress ?: 0L

    fun series(
        key: String,
        emoji: String,
        section: OsmaBadgeSection,
        titleRes: StringResource,
        tierIds: List<OsmaBadgeId>,
        thresholds: List<Long>,
        challenge: ChallengeType? = null,
    ): OsmaBadgeSeriesState {
        val members = pick(tierIds)
        return OsmaBadgeSeriesState(
            key = key,
            emoji = emoji,
            section = section,
            titleRes = titleRes,
            tierThresholds = thresholds,
            tierBadgeIds = tierIds,
            memberStates = members,
            progress = progressOf(members),
            challenge = challenge,
        )
    }

    val streak = series(
        "streak", "🌱", OsmaBadgeSection.STREAK, Res.string.osma_series_streak_title,
        listOf(
            OsmaBadgeId.STREAK_SALAWAT_7,
            OsmaBadgeId.STREAK_SALAWAT_30,
            OsmaBadgeId.STREAK_SALAWAT_100,
            OsmaBadgeId.STREAK_SALAWAT_365,
        ),
        STREAK_TIERS,
    )
    val lifetime = series(
        "lifetime", "🤍", OsmaBadgeSection.LIFETIME, Res.string.osma_series_lifetime_title,
        listOf(
            OsmaBadgeId.LIFETIME_SALAWAT_1K,
            OsmaBadgeId.LIFETIME_SALAWAT_10K,
            OsmaBadgeId.LIFETIME_SALAWAT_100K,
            OsmaBadgeId.LIFETIME_SALAWAT_1M,
        ),
        LIFETIME_TIERS,
    )
    val friday = byId[OsmaBadgeId.FRIDAY_SALAWAT_1000]
    val podium = byId[OsmaBadgeId.PODIUM_TOP3_ONCE]
    val khatma = series(
        "khatma", "📖", OsmaBadgeSection.SPECIAL, Res.string.osma_series_khatma_title,
        listOf(OsmaBadgeId.KHATMA_FIRST, OsmaBadgeId.KHATMA_FIVE),
        KHATMA_TIERS,
    )
    val albaqara = series(
        "albaqara", "🕋", OsmaBadgeSection.SPECIAL, Res.string.osma_series_albaqara_title,
        listOf(
            OsmaBadgeId.ALBAQARA_PAGES_48,
            OsmaBadgeId.ALBAQARA_PAGES_200,
            OsmaBadgeId.ALBAQARA_PAGES_500,
        ),
        ALBAQARA_TIERS,
    )

    val challengeSeries = ChallengeType.entries.map { challenge ->
        val ids = CHALLENGE_TIERS.mapNotNull { challengeOsmaBadgeId(challenge, it.toInt()) }
        series(
            key = "ch_${challenge.id}",
            emoji = challengeEmoji(challenge),
            section = OsmaBadgeSection.CHALLENGES,
            titleRes = Res.string.osma_series_streak_title,
            tierIds = ids,
            thresholds = CHALLENGE_TIERS,
            challenge = challenge,
        )
    }

    return buildList {
        add(OsmaDisplayCell.Series(streak))
        add(OsmaDisplayCell.Series(lifetime))
        friday?.let { add(OsmaDisplayCell.Single(it)) }
        podium?.let { add(OsmaDisplayCell.Single(it)) }
        add(OsmaDisplayCell.Series(khatma))
        add(OsmaDisplayCell.Series(albaqara))
        challengeSeries.forEach { add(OsmaDisplayCell.Series(it)) }
    }
}

/** Section subtitle shown above the first card index of each block. */
fun osmaSectionLabelForCardIndex(index: Int): OsmaBadgeSection? = when (index) {
    0 -> OsmaBadgeSection.STREAK
    3 -> OsmaBadgeSection.SPECIAL
    6 -> OsmaBadgeSection.CHALLENGES
    else -> null
}

internal fun challengeEmoji(challenge: ChallengeType): String = when (challenge) {
    ChallengeType.DHIKR -> "📿"
    ChallengeType.BAQIYAT -> "✨"
    ChallengeType.ISTIGHFAR -> "🤲"
    ChallengeType.ZABAD -> "🌊"
    ChallengeType.QURAN -> "📖"
    ChallengeType.GHARS -> "🌴"
    ChallengeType.ALF_HASANA -> "💎"
    ChallengeType.KALIMAT -> "⚖️"
    ChallengeType.HAWQALA -> "🛡️"
}
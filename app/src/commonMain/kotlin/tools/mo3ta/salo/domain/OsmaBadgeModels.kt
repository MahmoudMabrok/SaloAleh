package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.osma_badge_albaqara_200_desc
import tools.mo3ta.salo.generated.resources.osma_badge_albaqara_200_title
import tools.mo3ta.salo.generated.resources.osma_badge_albaqara_48_desc
import tools.mo3ta.salo.generated.resources.osma_badge_albaqara_48_title
import tools.mo3ta.salo.generated.resources.osma_badge_albaqara_500_desc
import tools.mo3ta.salo.generated.resources.osma_badge_albaqara_500_title
import tools.mo3ta.salo.generated.resources.osma_badge_challenge_days_desc
import tools.mo3ta.salo.generated.resources.osma_badge_challenge_days_title
import tools.mo3ta.salo.generated.resources.osma_badge_friday_1000_desc
import tools.mo3ta.salo.generated.resources.osma_badge_friday_1000_title
import tools.mo3ta.salo.generated.resources.osma_badge_khatma_1_desc
import tools.mo3ta.salo.generated.resources.osma_badge_khatma_1_title
import tools.mo3ta.salo.generated.resources.osma_badge_khatma_5_desc
import tools.mo3ta.salo.generated.resources.osma_badge_khatma_5_title
import tools.mo3ta.salo.generated.resources.osma_badge_lifetime_100k_desc
import tools.mo3ta.salo.generated.resources.osma_badge_lifetime_100k_title
import tools.mo3ta.salo.generated.resources.osma_badge_lifetime_10k_desc
import tools.mo3ta.salo.generated.resources.osma_badge_lifetime_10k_title
import tools.mo3ta.salo.generated.resources.osma_badge_lifetime_1k_desc
import tools.mo3ta.salo.generated.resources.osma_badge_lifetime_1k_title
import tools.mo3ta.salo.generated.resources.osma_badge_lifetime_1m_desc
import tools.mo3ta.salo.generated.resources.osma_badge_lifetime_1m_title
import tools.mo3ta.salo.generated.resources.osma_badge_podium_top3_desc
import tools.mo3ta.salo.generated.resources.osma_badge_podium_top3_title
import tools.mo3ta.salo.generated.resources.osma_badge_streak_100_desc
import tools.mo3ta.salo.generated.resources.osma_badge_streak_100_title
import tools.mo3ta.salo.generated.resources.osma_badge_streak_30_desc
import tools.mo3ta.salo.generated.resources.osma_badge_streak_30_title
import tools.mo3ta.salo.generated.resources.osma_badge_streak_365_desc
import tools.mo3ta.salo.generated.resources.osma_badge_streak_365_title
import tools.mo3ta.salo.generated.resources.osma_badge_streak_7_desc
import tools.mo3ta.salo.generated.resources.osma_badge_streak_7_title

/** Stable id for a single أوسمة (encouragement badge). */
enum class OsmaBadgeId(val storageKey: String) {
    STREAK_SALAWAT_7("osma_streak_7"),
    STREAK_SALAWAT_30("osma_streak_30"),
    STREAK_SALAWAT_100("osma_streak_100"),
    STREAK_SALAWAT_365("osma_streak_365"),
    LIFETIME_SALAWAT_1K("osma_lifetime_1k"),
    LIFETIME_SALAWAT_10K("osma_lifetime_10k"),
    LIFETIME_SALAWAT_100K("osma_lifetime_100k"),
    LIFETIME_SALAWAT_1M("osma_lifetime_1m"),
    FRIDAY_SALAWAT_1000("osma_friday_1000"),
    KHATMA_FIRST("osma_khatma_1"),
    KHATMA_FIVE("osma_khatma_5"),
    ALBAQARA_PAGES_48("osma_albaqara_48"),
    ALBAQARA_PAGES_200("osma_albaqara_200"),
    ALBAQARA_PAGES_500("osma_albaqara_500"),
    PODIUM_TOP3_ONCE("osma_podium_top3"),
    // Challenge win-day milestones — one badge per (challenge, threshold).
    CH_DHIKR_7("osma_ch_dhikr_7"),
    CH_DHIKR_30("osma_ch_dhikr_30"),
    CH_DHIKR_100("osma_ch_dhikr_100"),
    CH_BAQIYAT_7("osma_ch_baqiyat_7"),
    CH_BAQIYAT_30("osma_ch_baqiyat_30"),
    CH_BAQIYAT_100("osma_ch_baqiyat_100"),
    CH_ISTIGHFAR_7("osma_ch_istighfar_7"),
    CH_ISTIGHFAR_30("osma_ch_istighfar_30"),
    CH_ISTIGHFAR_100("osma_ch_istighfar_100"),
    CH_ZABAD_7("osma_ch_zabad_7"),
    CH_ZABAD_30("osma_ch_zabad_30"),
    CH_ZABAD_100("osma_ch_zabad_100"),
    CH_QURAN_7("osma_ch_quran_7"),
    CH_QURAN_30("osma_ch_quran_30"),
    CH_QURAN_100("osma_ch_quran_100"),
    CH_GHARS_7("osma_ch_ghars_7"),
    CH_GHARS_30("osma_ch_ghars_30"),
    CH_GHARS_100("osma_ch_ghars_100"),
    CH_ALF_HASANA_7("osma_ch_alf_hasana_7"),
    CH_ALF_HASANA_30("osma_ch_alf_hasana_30"),
    CH_ALF_HASANA_100("osma_ch_alf_hasana_100"),
    CH_KALIMAT_7("osma_ch_kalimat_7"),
    CH_KALIMAT_30("osma_ch_kalimat_30"),
    CH_KALIMAT_100("osma_ch_kalimat_100"),
    CH_HAWQALA_7("osma_ch_hawqala_7"),
    CH_HAWQALA_30("osma_ch_hawqala_30"),
    CH_HAWQALA_100("osma_ch_hawqala_100"),
}

enum class OsmaBadgeSection {
    STREAK,
    LIFETIME,
    SPECIAL,
    CHALLENGES,
}

data class OsmaBadgeDefinition(
    val id: OsmaBadgeId,
    val emoji: String,
    val section: OsmaBadgeSection,
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val titleArgs: List<Any> = emptyList(),
    val descriptionArgs: List<Any> = emptyList(),
    val target: Long,
    val progressKind: OsmaBadgeProgressKind,
    val prestige: Int,
)

sealed class OsmaBadgeProgressKind {
    data object SalawatStreakBest : OsmaBadgeProgressKind()
    data object SalawatLifetime : OsmaBadgeProgressKind()
    data object FridaySalawatPeak : OsmaBadgeProgressKind()
    data object KhatmaCompletedCount : OsmaBadgeProgressKind()
    data object AlbaqaraLifetimePages : OsmaBadgeProgressKind()
    data object PodiumTop3Finishes : OsmaBadgeProgressKind()
    data class ChallengeWinDays(val challenge: ChallengeType) : OsmaBadgeProgressKind()
}

data class OsmaBadgeSignals(
    val bestSalawatStreak: Int = 0,
    val lifetimeSalawat: Long = 0,
    val bestFridaySalawat: Int = 0,
    val completedKhatmas: Int = 0,
    val albaqaraLifetimePages: Int = 0,
    val podiumTop3Finishes: Int = 0,
    val challengeWinDays: Map<ChallengeType, Int> = emptyMap(),
)

data class OsmaBadgeState(
    val definition: OsmaBadgeDefinition,
    val unlocked: Boolean,
    val unlockedAt: LocalDate?,
    val progress: Long,
    val target: Long,
)

data class OsmaBadgeUnlock(
    val id: OsmaBadgeId,
    val unlockedAt: LocalDate,
)

/** All encouragement badges shown in the «أوسمة» grid (order preserved). */
val OSMA_BADGE_CATALOG: List<OsmaBadgeDefinition> = buildList {
    fun streak(id: OsmaBadgeId, emoji: String, target: Int, titleRes: StringResource, descRes: StringResource) {
        add(
            OsmaBadgeDefinition(
                id = id,
                emoji = emoji,
                section = OsmaBadgeSection.STREAK,
                titleRes = titleRes,
                descriptionRes = descRes,
                target = target.toLong(),
                progressKind = OsmaBadgeProgressKind.SalawatStreakBest,
                prestige = target,
            ),
        )
    }
    streak(OsmaBadgeId.STREAK_SALAWAT_7, "🌱", 7, Res.string.osma_badge_streak_7_title, Res.string.osma_badge_streak_7_desc)
    streak(OsmaBadgeId.STREAK_SALAWAT_30, "🌿", 30, Res.string.osma_badge_streak_30_title, Res.string.osma_badge_streak_30_desc)
    streak(OsmaBadgeId.STREAK_SALAWAT_100, "🌳", 100, Res.string.osma_badge_streak_100_title, Res.string.osma_badge_streak_100_desc)
    streak(OsmaBadgeId.STREAK_SALAWAT_365, "✨", 365, Res.string.osma_badge_streak_365_title, Res.string.osma_badge_streak_365_desc)

    fun lifetime(id: OsmaBadgeId, emoji: String, target: Long, titleRes: StringResource, descRes: StringResource, prestige: Int) {
        add(
            OsmaBadgeDefinition(
                id = id,
                emoji = emoji,
                section = OsmaBadgeSection.LIFETIME,
                titleRes = titleRes,
                descriptionRes = descRes,
                target = target,
                progressKind = OsmaBadgeProgressKind.SalawatLifetime,
                prestige = prestige,
            ),
        )
    }
    lifetime(OsmaBadgeId.LIFETIME_SALAWAT_1K, "🤍", 1_000, Res.string.osma_badge_lifetime_1k_title, Res.string.osma_badge_lifetime_1k_desc, 1)
    lifetime(OsmaBadgeId.LIFETIME_SALAWAT_10K, "💫", 10_000, Res.string.osma_badge_lifetime_10k_title, Res.string.osma_badge_lifetime_10k_desc, 2)
    lifetime(OsmaBadgeId.LIFETIME_SALAWAT_100K, "🌙", 100_000, Res.string.osma_badge_lifetime_100k_title, Res.string.osma_badge_lifetime_100k_desc, 3)
    lifetime(OsmaBadgeId.LIFETIME_SALAWAT_1M, "🏆", 1_000_000, Res.string.osma_badge_lifetime_1m_title, Res.string.osma_badge_lifetime_1m_desc, 4)

    add(
        OsmaBadgeDefinition(
            id = OsmaBadgeId.FRIDAY_SALAWAT_1000,
            emoji = "🕌",
            section = OsmaBadgeSection.SPECIAL,
            titleRes = Res.string.osma_badge_friday_1000_title,
            descriptionRes = Res.string.osma_badge_friday_1000_desc,
            target = 1_000,
            progressKind = OsmaBadgeProgressKind.FridaySalawatPeak,
            prestige = 10,
        ),
    )
    add(
        OsmaBadgeDefinition(
            id = OsmaBadgeId.KHATMA_FIRST,
            emoji = "📖",
            section = OsmaBadgeSection.SPECIAL,
            titleRes = Res.string.osma_badge_khatma_1_title,
            descriptionRes = Res.string.osma_badge_khatma_1_desc,
            target = 1,
            progressKind = OsmaBadgeProgressKind.KhatmaCompletedCount,
            prestige = 20,
        ),
    )
    add(
        OsmaBadgeDefinition(
            id = OsmaBadgeId.KHATMA_FIVE,
            emoji = "📚",
            section = OsmaBadgeSection.SPECIAL,
            titleRes = Res.string.osma_badge_khatma_5_title,
            descriptionRes = Res.string.osma_badge_khatma_5_desc,
            target = 5,
            progressKind = OsmaBadgeProgressKind.KhatmaCompletedCount,
            prestige = 21,
        ),
    )
    add(
        OsmaBadgeDefinition(
            id = OsmaBadgeId.ALBAQARA_PAGES_48,
            emoji = "🕋",
            section = OsmaBadgeSection.SPECIAL,
            titleRes = Res.string.osma_badge_albaqara_48_title,
            descriptionRes = Res.string.osma_badge_albaqara_48_desc,
            target = 48,
            progressKind = OsmaBadgeProgressKind.AlbaqaraLifetimePages,
            prestige = 15,
        ),
    )
    add(
        OsmaBadgeDefinition(
            id = OsmaBadgeId.ALBAQARA_PAGES_200,
            emoji = "📜",
            section = OsmaBadgeSection.SPECIAL,
            titleRes = Res.string.osma_badge_albaqara_200_title,
            descriptionRes = Res.string.osma_badge_albaqara_200_desc,
            target = 200,
            progressKind = OsmaBadgeProgressKind.AlbaqaraLifetimePages,
            prestige = 16,
        ),
    )
    add(
        OsmaBadgeDefinition(
            id = OsmaBadgeId.ALBAQARA_PAGES_500,
            emoji = "⭐",
            section = OsmaBadgeSection.SPECIAL,
            titleRes = Res.string.osma_badge_albaqara_500_title,
            descriptionRes = Res.string.osma_badge_albaqara_500_desc,
            target = 500,
            progressKind = OsmaBadgeProgressKind.AlbaqaraLifetimePages,
            prestige = 17,
        ),
    )
    add(
        OsmaBadgeDefinition(
            id = OsmaBadgeId.PODIUM_TOP3_ONCE,
            emoji = "🥇",
            section = OsmaBadgeSection.SPECIAL,
            titleRes = Res.string.osma_badge_podium_top3_title,
            descriptionRes = Res.string.osma_badge_podium_top3_desc,
            target = 1,
            progressKind = OsmaBadgeProgressKind.PodiumTop3Finishes,
            prestige = 30,
        ),
    )

    val challengeMilestones = listOf(7, 30, 100)
    ChallengeType.entries.forEach { challenge ->
        challengeMilestones.forEach { days ->
            val id = challengeOsmaBadgeId(challenge, days) ?: return@forEach
            add(
                OsmaBadgeDefinition(
                    id = id,
                    emoji = challengeEmoji(challenge),
                    section = OsmaBadgeSection.CHALLENGES,
                    titleRes = Res.string.osma_badge_challenge_days_title,
                    descriptionRes = Res.string.osma_badge_challenge_days_desc,
                    titleArgs = listOf(days),
                    descriptionArgs = listOf(days),
                    target = days.toLong(),
                    progressKind = OsmaBadgeProgressKind.ChallengeWinDays(challenge),
                    prestige = days + challenge.ordinal,
                ),
            )
        }
    }
}

fun challengeOsmaBadgeId(challenge: ChallengeType, winDays: Int): OsmaBadgeId? = when (challenge) {
    ChallengeType.DHIKR -> when (winDays) {
        7 -> OsmaBadgeId.CH_DHIKR_7
        30 -> OsmaBadgeId.CH_DHIKR_30
        100 -> OsmaBadgeId.CH_DHIKR_100
        else -> null
    }
    ChallengeType.BAQIYAT -> when (winDays) {
        7 -> OsmaBadgeId.CH_BAQIYAT_7
        30 -> OsmaBadgeId.CH_BAQIYAT_30
        100 -> OsmaBadgeId.CH_BAQIYAT_100
        else -> null
    }
    ChallengeType.ISTIGHFAR -> when (winDays) {
        7 -> OsmaBadgeId.CH_ISTIGHFAR_7
        30 -> OsmaBadgeId.CH_ISTIGHFAR_30
        100 -> OsmaBadgeId.CH_ISTIGHFAR_100
        else -> null
    }
    ChallengeType.ZABAD -> when (winDays) {
        7 -> OsmaBadgeId.CH_ZABAD_7
        30 -> OsmaBadgeId.CH_ZABAD_30
        100 -> OsmaBadgeId.CH_ZABAD_100
        else -> null
    }
    ChallengeType.QURAN -> when (winDays) {
        7 -> OsmaBadgeId.CH_QURAN_7
        30 -> OsmaBadgeId.CH_QURAN_30
        100 -> OsmaBadgeId.CH_QURAN_100
        else -> null
    }
    ChallengeType.GHARS -> when (winDays) {
        7 -> OsmaBadgeId.CH_GHARS_7
        30 -> OsmaBadgeId.CH_GHARS_30
        100 -> OsmaBadgeId.CH_GHARS_100
        else -> null
    }
    ChallengeType.ALF_HASANA -> when (winDays) {
        7 -> OsmaBadgeId.CH_ALF_HASANA_7
        30 -> OsmaBadgeId.CH_ALF_HASANA_30
        100 -> OsmaBadgeId.CH_ALF_HASANA_100
        else -> null
    }
    ChallengeType.KALIMAT -> when (winDays) {
        7 -> OsmaBadgeId.CH_KALIMAT_7
        30 -> OsmaBadgeId.CH_KALIMAT_30
        100 -> OsmaBadgeId.CH_KALIMAT_100
        else -> null
    }
    ChallengeType.HAWQALA -> when (winDays) {
        7 -> OsmaBadgeId.CH_HAWQALA_7
        30 -> OsmaBadgeId.CH_HAWQALA_30
        100 -> OsmaBadgeId.CH_HAWQALA_100
        else -> null
    }
}

/** Highest-prestige unlocked badge for a small leaderboard adornment (local user only). */
fun topUnlockedOsmaBadge(states: List<OsmaBadgeState>): OsmaBadgeState? =
    states.filter { it.unlocked }.maxByOrNull { it.definition.prestige }

private fun challengeEmoji(challenge: ChallengeType): String = when (challenge) {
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

fun challengeTypeFromOsmaProgress(kind: OsmaBadgeProgressKind): ChallengeType? =
    (kind as? OsmaBadgeProgressKind.ChallengeWinDays)?.challenge
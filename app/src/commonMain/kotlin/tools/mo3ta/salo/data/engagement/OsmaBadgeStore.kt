package tools.mo3ta.salo.data.engagement

import com.russhwolf.settings.Settings
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import tools.mo3ta.salo.domain.Achievement
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.OsmaBadgeEvaluator
import tools.mo3ta.salo.domain.OsmaBadgeId
import tools.mo3ta.salo.domain.OsmaBadgeSignals
import tools.mo3ta.salo.domain.OsmaBadgeState
import tools.mo3ta.salo.domain.OsmaBadgeUnlock
import tools.mo3ta.salo.domain.OSMA_BADGE_CATALOG

/**
 * Local persistence for أوسمة (encouragement badges): unlock dates, announcement queue,
 * and auxiliary peaks used for evaluation (lifetime salawat ledger, best Friday, etc.).
 */
class OsmaBadgeStore(private val settings: Settings) {

    fun unlockedDates(): Map<OsmaBadgeId, LocalDate> {
        val raw = settings.getStringOrNull(KEY_UNLOCKED) ?: return emptyMap()
        val entries = runCatching { json.decodeFromString<List<UnlockEntry>>(raw) }.getOrDefault(emptyList())
        return entries.associate { OsmaBadgeId.entries.first { e -> e.storageKey == it.key } to LocalDate.parse(it.date) }
    }

    fun isUnlocked(id: OsmaBadgeId): Boolean = unlockedDates().containsKey(id)

    fun recordUnlocks(unlocks: List<OsmaBadgeUnlock>) {
        if (unlocks.isEmpty()) return
        val current = unlockedDates().toMutableMap()
        unlocks.forEach { u ->
            if (!current.containsKey(u.id)) current[u.id] = u.unlockedAt
        }
        persistUnlocks(current)
    }

    fun peekUnannouncedUnlock(): OsmaBadgeId? {
        val announced = announcedIds()
        return unlockedDates().keys.firstOrNull { it !in announced }
    }

    fun markAnnounced(id: OsmaBadgeId) {
        val announced = announcedIds().toMutableSet()
        if (announced.add(id)) {
            settings.putString(KEY_ANNOUNCED, json.encodeToString(announced.map { it.storageKey }.sorted()))
        }
    }

    fun lifetimeSalawat(): Long = settings.getLong(KEY_LIFETIME_SALAWAT, 0L)

    fun noteLifetimeSalawat(total: Long) {
        if (total <= 0) return
        val prev = lifetimeSalawat()
        if (total > prev) settings.putLong(KEY_LIFETIME_SALAWAT, total)
    }

    fun addLocalSalawat(delta: Int) {
        if (delta <= 0) return
        settings.putLong(KEY_LIFETIME_SALAWAT, lifetimeSalawat() + delta)
    }

    fun bestFridaySalawat(): Int = settings.getInt(KEY_BEST_FRIDAY, 0)

    /** Call when today's Cairo salawat progress changes; updates Friday peak if applicable. */
    fun noteDailySalawatProgress(today: LocalDate, cairoDayProgress: Int) {
        if (today.dayOfWeek != DayOfWeek.FRIDAY) return
        if (cairoDayProgress > bestFridaySalawat()) {
            settings.putInt(KEY_BEST_FRIDAY, cairoDayProgress)
        }
    }

    fun ensureBackfillRan(): Boolean = settings.getBoolean(KEY_BACKFILL_DONE, false)

    fun markBackfillDone() {
        settings.putBoolean(KEY_BACKFILL_DONE, true)
    }

    /**
     * One-time migration from existing local history (rank rounds, streak flags, etc.)
     * into unlock records without requiring re-earning.
     */
    fun backfillFromLegacy(
        today: LocalDate,
        roundStreakBest: Int,
        engagementStore: EngagementStore,
        rankAchievements: List<Achievement.RankAchievement>,
        challengeWinCounts: Map<ChallengeType, Int>,
        completedKhatmas: Int,
        albaqaraLifetime: Int,
        lifetimeHint: Long?,
    ) {
        if (ensureBackfillRan()) return
        lifetimeHint?.let { noteLifetimeSalawat(it) }

        val signals = OsmaBadgeSignals(
            bestSalawatStreak = roundStreakBest,
            lifetimeSalawat = lifetimeSalawat(),
            bestFridaySalawat = bestFridaySalawat(),
            completedKhatmas = completedKhatmas,
            albaqaraLifetimePages = albaqaraLifetime,
            podiumTop3Finishes = rankAchievements.count { it.rank in 1..3 },
            challengeWinDays = challengeWinCounts,
        )
        val existing = unlockedDates().keys
        val unlocks = OsmaBadgeEvaluator.newlyUnlocked(signals, existing, today)

        // Legacy engagement streak badges (app-open) predate salawat streak o sma — do not map 1:1.
        // Rank achievements already imply participation; podium badge uses rank list above.
        if (engagementStore.getCurrentStreak() >= 7 && OsmaBadgeId.STREAK_SALAWAT_7 !in existing) {
            // no-op: salawat streak is separate
        }

        recordUnlocks(unlocks)
        markBackfillDone()
    }

    fun buildStates(signals: OsmaBadgeSignals): List<OsmaBadgeState> =
        OsmaBadgeEvaluator.evaluateAll(signals, unlockedDates())

    private fun persistUnlocks(map: Map<OsmaBadgeId, LocalDate>) {
        val encoded = map.entries
            .sortedBy { it.key.storageKey }
            .map { UnlockEntry(it.key.storageKey, it.value.toString()) }
        settings.putString(KEY_UNLOCKED, json.encodeToString(encoded))
    }

    private fun announcedIds(): Set<OsmaBadgeId> {
        val raw = settings.getStringOrNull(KEY_ANNOUNCED) ?: return emptySet()
        val keys = runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
        return keys.mapNotNull { k -> OsmaBadgeId.entries.find { it.storageKey == k } }.toSet()
    }

    @Serializable
    private data class UnlockEntry(val key: String, val date: String)

    private companion object {
        const val KEY_UNLOCKED = "osma_badges_unlocked"
        const val KEY_ANNOUNCED = "osma_badges_announced"
        const val KEY_LIFETIME_SALAWAT = "osma_lifetime_salawat"
        const val KEY_BEST_FRIDAY = "osma_best_friday_salawat"
        const val KEY_BACKFILL_DONE = "osma_badges_backfill_done"
        val json = Json { ignoreUnknownKeys = true }
    }
}

fun osmaBadgeCountUnlocked(store: OsmaBadgeStore): Int =
    store.unlockedDates().size

fun osmaBadgeCatalogSize(): Int = OSMA_BADGE_CATALOG.size
package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate

object OsmaBadgeEvaluator {

    fun progressFor(definition: OsmaBadgeDefinition, signals: OsmaBadgeSignals): Long =
        when (val kind = definition.progressKind) {
            OsmaBadgeProgressKind.SalawatStreakBest -> signals.bestSalawatStreak.toLong()
            OsmaBadgeProgressKind.SalawatLifetime -> signals.lifetimeSalawat
            OsmaBadgeProgressKind.FridaySalawatPeak -> signals.bestFridaySalawat.toLong()
            OsmaBadgeProgressKind.KhatmaCompletedCount -> signals.completedKhatmas.toLong()
            OsmaBadgeProgressKind.AlbaqaraLifetimePages -> signals.albaqaraLifetimePages.toLong()
            OsmaBadgeProgressKind.PodiumTop3Finishes -> signals.podiumTop3Finishes.toLong()
            is OsmaBadgeProgressKind.ChallengeWinDays ->
                (signals.challengeWinDays[kind.challenge] ?: 0).toLong()
        }

    fun isUnlocked(definition: OsmaBadgeDefinition, signals: OsmaBadgeSignals): Boolean =
        progressFor(definition, signals) >= definition.target

    fun evaluateAll(
        signals: OsmaBadgeSignals,
        unlockedDates: Map<OsmaBadgeId, LocalDate>,
    ): List<OsmaBadgeState> =
        OSMA_BADGE_CATALOG.map { def ->
            val progress = progressFor(def, signals)
            val unlockedAt = unlockedDates[def.id]
            val unlocked = unlockedAt != null || progress >= def.target
            OsmaBadgeState(
                definition = def,
                unlocked = unlocked,
                unlockedAt = unlockedAt,
                progress = progress,
                target = def.target,
            )
        }

    /** Newly earned badges compared with what is already stored. */
    fun newlyUnlocked(
        signals: OsmaBadgeSignals,
        alreadyUnlocked: Set<OsmaBadgeId>,
        today: LocalDate,
    ): List<OsmaBadgeUnlock> =
        OSMA_BADGE_CATALOG
            .filter { it.id !in alreadyUnlocked && isUnlocked(it, signals) }
            .map { OsmaBadgeUnlock(it.id, today) }
}
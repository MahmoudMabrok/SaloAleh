package tools.mo3ta.salo.presentation

import kotlinx.datetime.Instant
import tools.mo3ta.salo.domain.Achievement
import tools.mo3ta.salo.domain.OsmaBadgeId
import tools.mo3ta.salo.domain.HeroesBoard
import tools.mo3ta.salo.domain.MOHAMED_LOVERS_MANUAL_DAILY_CAP
import tools.mo3ta.salo.domain.league.LeagueStanding

data class MohamedLoversLeaderboardEntry(
    val rank: Int,
    val displayTag: String,
    val totalCount: Int,
    val isCurrentUser: Boolean,
    val uid: String = "",
    val rankChange: String = "",
    val scoreMasked: Boolean = false,
    val isSupporter: Boolean = false,
    val dailyBadge: String? = null,
    val roundStreak: Int? = null,
    val goldMedals: Int? = null,
    val silverMedals: Int? = null,
    val bronzeMedals: Int? = null,
    /** Local-only top أوسمة emoji beside the current user's name on the leaderboard. */
    val osmaBadgeEmoji: String? = null,
){
    val displayedRank = if (rank > 0) "#$rank " else ""
}

enum class MohamedLoversStatus { WaitingNetwork, FirebaseOff, Open }

sealed interface MohamedLoversError {
    data object Connection : MohamedLoversError
    data class Raw(val message: String) : MohamedLoversError
}

data class MohamedLoversUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isSavingSession: Boolean = false,
    val countryCode: String = "",
    val selfDisplayTag: String = "",
    val status: MohamedLoversStatus = MohamedLoversStatus.WaitingNetwork,
    val firebaseConfigured: Boolean = true,
    val roundKey: String? = null,
    val roundEndLabel: String = "",
    val roundEndInstant: Instant? = null,
    /** Last 12h before round close: other players' weekly/daily counts are hidden in the UI. */
    val roundScoreMaskActive: Boolean = false,
    val roundScoreMaskEnabled: Boolean = true,
    /** Peer leagues UI — from Firebase Remote Config `leagues_enabled` (default false). */
    val leaguesEnabled: Boolean = false,
    /** Live division snapshot for the signed-in user; null while loading or when not placed. */
    val leagueStanding: LeagueStanding? = null,
    val networkTimeLabel: String = "",
    val canCount: Boolean = false,
    val syncedTotal: Int = 0,
    val sessionClicks: Int = 0,
    // Running total of competition salawat credited this Cairo day (drives the daily leaderboard).
    val todayCount: Int = 0,
    val isWinner: Boolean = false,
    val winnerCode: String = "",
    val selfEntry: MohamedLoversLeaderboardEntry? = null,
    val selfInTop: Boolean = false,
    val topPlayers: List<MohamedLoversLeaderboardEntry> = emptyList(),
    val isUsingDailyLeaderboard: Boolean = true,
    val isSwitchingLeaderboardMode: Boolean = false,
    val showDailyLeaderboardPromo: Boolean = false,
    val isLoadingLiveLeaderboard: Boolean = false,
    val error: MohamedLoversError? = null,
    val roundTotal: Int = 0,
    val roundPlayerCount: Int = 0,
    /** Weekly competition score shown locally (pending taps + synced remote) for the active round. */
    val roundCompetitionScore: Int = 0,
    val showNewRoundLeaderboardEmpty: Boolean = false,
    val allTimeTotal: Long = 0L,
    /** The player's own total over every *closed* round (`users/{uid}/allTimeTotal`); null until fetched. */
    val selfClosedRoundsTotal: Long? = null,
    val showHadithDialog: Boolean = false,

    // Round end results (banner + full-screen, shown once per completed round)
    val showRoundEndBanner: Boolean = false,
    val showRoundEndResults: Boolean = false,
    /** Closed-round id currently presented in [RoundEndResultsScreen]; used when persisting the seen flag. */
    val roundResultsOverlayRound: String? = null,
    val winnersTop3: List<MohamedLoversLeaderboardEntry> = emptyList(),
    val recapRank: Int = 0,
    val recapTotalPlayers: Int = 0,
    val recapIsPersonalBest: Boolean = false,
    val recapTapsDelta: Int = 0,
    val roundEndAchievement: Achievement.RankAchievement? = null,

    // Streak grace dialog
    val showGraceWarning: Boolean = false,

    // Manual salawat import
    val showManualSalawatSheet: Boolean = false,
    val isSubmittingManualSalawat: Boolean = false,
    // Remaining manual ("record external") allowance for today (cap resets each Cairo day).
    val manualRemaining: Int = MOHAMED_LOVERS_MANUAL_DAILY_CAP,

    // Daily goal
    val dailyGoalTarget: Int = 0,
    val dailyGoalProgress: Int = 0,
    val dailyGoalJustCompleted: Boolean = false,

    // Per-round daily salawat streak ("perfect week" badge)
    val roundStreak: Int = 0,
    val roundStreakCelebration: Achievement.RoundStreakBadge? = null,
    val pendingOsmaBadgeUnlock: OsmaBadgeId? = null,
    val selfTopOsmaBadgeEmoji: String? = null,
    val streakFreezeRemaining: Int = 0,
    val streakMissedDays: Int = 0,
    val streakAtRisk: Boolean = false,
    val streakFreezeUntil: String? = null,
    val showStreakResetWarning: Boolean = false,
    val showStreakFreezeDialog: Boolean = false,

    // New round transition
    val showNewRoundCountdown: Boolean = false,

    // Motivation: overtake alerts
    val overtakeRank: Int? = null,

    // Motivation: daily milestone celebration
    val milestoneThreshold: Int? = null,
    val milestoneBadgeKey: String? = null,
    val currentDailyBadge: String? = null,

    // Daily competition push cap: salawat dropped by the last flush because the day's cap was
    // already spent. One-shot — the screen shows it as a toast and clears it.
    val dailyCapDiscarded: Int? = null,
    // Today's count was raised to the server-published daily badge value (local progress was
    // behind the badge the server already recorded). One-shot, shown as a toast.
    val badgeAdjustedTo: Int? = null,

    // Anti-cheat quarantine (server-owned strictMode flag): the main tap is disabled, counting
    // is online-only and per-interaction, nothing stored locally is published, and the user
    // sees a warning until the flag is lifted. See StrictModeInfo.
    val isStrictMode: Boolean = false,
    val showStrictModeAlarm: Boolean = false,
    // One-shot: user tried the disabled tap while quarantined.
    val strictModeBlocked: Boolean = false,
    // One-shot: a quarantined count could not be pushed because the device is offline.
    val strictModeNeedsInternet: Boolean = false,

    // Motivation: rank movement summary
    val rankMovementDelta: Int? = null,
    val rankMovementOldRank: Int = 0,
    val rankMovementNewRank: Int = 0,

    // Idle salawat tracking
    val lastSalawatElapsedMinutes: Long? = null,

    // Heart index
    val heartScore: Int = 0,
    val showHeartRefillNudge: Boolean = false,

    // Heroes / champions of the day
    val heroesBoard: HeroesBoard? = null,
    val showHeroesSheet: Boolean = false,
    val heroesLoading: Boolean = false,
) {
    /**
     * The player's lifetime salawat: every closed round (stamped by the Friday aggregate) plus what
     * they have in the current round, synced or still pending. Null until the closed-round total is
     * fetched, so the UI never shows a partial lifetime figure.
     */
    val selfAllTimeTotal: Long?
        get() = selfClosedRoundsTotal?.let { it + syncedTotal + sessionClicks }
}

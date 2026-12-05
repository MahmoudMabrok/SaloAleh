package tools.mo3ta.salo.domain

/**
 * Whether the weekly leaderboard should show the post-close "new round, no server
 * scaffolding yet" empty state instead of a generic empty list or blocking loader.
 */
object NewRoundLeaderboardLogic {
    fun showNewRoundEmpty(
        isDailyLeaderboard: Boolean,
        roundPlayerCount: Int,
        topPlayerCount: Int,
        isLoading: Boolean,
        firebaseConfigured: Boolean,
    ): Boolean =
        firebaseConfigured &&
            !isDailyLeaderboard &&
            !isLoading &&
            roundPlayerCount == 0 &&
            topPlayerCount == 0
}
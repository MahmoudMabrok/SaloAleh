package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NewRoundLeaderboardLogicTest {

    @Test
    fun weekly_empty_board_without_server_scaffolding() {
        assertTrue(
            NewRoundLeaderboardLogic.showNewRoundEmpty(
                isDailyLeaderboard = false,
                roundPlayerCount = 0,
                topPlayerCount = 0,
                isLoading = false,
                firebaseConfigured = true,
            ),
        )
    }

    @Test
    fun daily_or_loading_never_shows_new_round_empty() {
        assertFalse(
            NewRoundLeaderboardLogic.showNewRoundEmpty(
                isDailyLeaderboard = true,
                roundPlayerCount = 0,
                topPlayerCount = 0,
                isLoading = false,
                firebaseConfigured = true,
            ),
        )
        assertFalse(
            NewRoundLeaderboardLogic.showNewRoundEmpty(
                isDailyLeaderboard = false,
                roundPlayerCount = 0,
                topPlayerCount = 0,
                isLoading = true,
                firebaseConfigured = true,
            ),
        )
    }
}
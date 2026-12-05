package tools.mo3ta.salo.notification

import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationActionTest {

    @Test
    fun khatmaWirdWireValue_roundTrips() {
        assertEquals(
            NotificationAction.OPEN_QURAN_KHATMA,
            NotificationAction.from(NotificationAction.OPEN_QURAN_KHATMA.wireValue()),
        )
    }

    @Test
    fun missingAction_defaultsToLeaderboard() {
        assertEquals(NotificationAction.OPEN_LEADERBOARD, NotificationAction.from(null))
    }

    @Test
    fun explicitLeaderboardWireValue_roundTrips() {
        assertEquals(
            NotificationAction.OPEN_LEADERBOARD,
            NotificationAction.from(NotificationAction.OPEN_LEADERBOARD.wireValue()),
        )
    }
}
package tools.mo3ta.salo.domain

/** Completed phrase cycles per day that count as a baqiyat challenge win. */
const val BAQIYAT_CHALLENGE_DAILY_GOAL = 10

data class BaqiyatLeaderboardEntry(
    val uid: String,
    val countryCode: String,
    val count: Int,
    val rank: Int,
    val rankChange: String = "same",
    val nickname: String = "",
    val streak: Int = 0,
    val goldMedals: Int = 0,
    val silverMedals: Int = 0,
    val bronzeMedals: Int = 0,
    val isSupporter: Boolean = false,
)

data class BaqiyatDayStats(
    val rank: Int = 0,
    val participantCount: Int = 0,
    val totalTodayBaqiyat: Int = 0,
)

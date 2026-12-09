package tools.mo3ta.salo.domain.league

/** Server tier id; maps to respectful Arabic tier names in strings. */
enum class LeagueTier(val id: String) {
    Baraka("baraka"),
    Nur("nur"),
    Fidda("fidda"),
    Dhahab("dhahab"),
    Fadaa("fadaa"),
    ;

    fun promoted(): LeagueTier = entries.getOrElse(ordinal + 1) { this }
    fun relegated(): LeagueTier = entries.getOrElse(ordinal - 1) { this }

    companion object {
        fun fromId(id: String): LeagueTier? = entries.find { it.id == id }
    }
}

enum class LeagueZone {
    Promotion,
    Safe,
    Relegation,
}

data class LeagueMember(
    val uid: String,
    val displayName: String,
    val countryCode: String,
    val weeklyScore: Int,
    val isCurrentUser: Boolean,
)

data class LeagueStanding(
    val tier: LeagueTier,
    val groupSize: Int,
    val myRank: Int,
    val myWeeklyScore: Int,
    val zone: LeagueZone,
    val members: List<LeagueMember>,
    val promoteCount: Int = LeagueRules.PROMOTE_COUNT,
    val relegateCount: Int = LeagueRules.RELEGATE_COUNT,
    val roundEndsAtEpochSeconds: Long,
)
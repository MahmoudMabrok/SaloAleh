package tools.mo3ta.salo.domain.league

/** Matches [scripts.round-results-utils] anonymous label in league JSON. */
const val LEAGUE_ANONYMOUS_NAME_AR = "مجهول"

/**
 * Display name for a league row — same rules as [buildMohamedLoversDisplayTag]: published nickname
 * when present, otherwise the last six characters of the public uid.
 */
fun leagueDisplayName(uid: String, publishedName: String): String {
    val trimmed = publishedName.trim()
    if (trimmed.isNotEmpty() && trimmed != LEAGUE_ANONYMOUS_NAME_AR) return trimmed
    val suffix = uid.takeLast(6).uppercase()
    return suffix.ifBlank { LEAGUE_ANONYMOUS_NAME_AR }
}

data class LeaguePlayerHint(
    val uid: String,
    val nickname: String,
    val countryCode: String,
)

/** Overlay fresher nicknames from the weekly leaderboard (top-N + self) without extra network reads. */
fun enrichLeagueStanding(
    standing: LeagueStanding,
    hints: List<LeaguePlayerHint>,
): LeagueStanding {
  if (hints.isEmpty()) return standing.normalizeMemberNames()
  val byUid = hints.associateBy { it.uid }
  val members = standing.members.map { member ->
      val hint = byUid[member.uid] ?: return@map member.withResolvedName()
      val nickname = hint.nickname.trim()
      val country = hint.countryCode.trim().uppercase()
      member.copy(
          displayName = leagueDisplayName(member.uid, nickname.ifBlank { member.displayName }),
          countryCode = country.ifBlank { member.countryCode },
      )
  }
  return standing.copy(members = members)
}

private fun LeagueStanding.normalizeMemberNames(): LeagueStanding =
    copy(members = members.map { it.withResolvedName() })

private fun LeagueMember.withResolvedName(): LeagueMember =
    copy(displayName = leagueDisplayName(uid, displayName))
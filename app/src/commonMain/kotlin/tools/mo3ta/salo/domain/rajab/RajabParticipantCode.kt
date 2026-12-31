package tools.mo3ta.salo.domain.rajab

/**
 * Short public label for Rajab community lists (last six of persisted uid), matching
 * [tools.mo3ta.salo.domain.league.leagueDisplayName] when no nickname is shown.
 */
fun rajabPublicParticipantCode(uid: String): String =
    uid.takeLast(6).uppercase().ifBlank { "------" }
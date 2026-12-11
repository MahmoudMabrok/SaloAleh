package tools.mo3ta.salo.domain

/** Re-rank members for a period using counts already on each row (no network). */
fun rankGroupMembers(
    rows: List<FriendGroupMemberRow>,
    period: GroupLeaderboardPeriod,
): List<FriendGroupMemberRow> =
    rows
        .sortedWith(
            compareByDescending<FriendGroupMemberRow> { it.score(period) }
                .thenBy { it.displayName },
        )
        .mapIndexed { index, row -> row.copy(rank = index + 1) }
package tools.mo3ta.salo.presentation

/** One-shot navigation from the groups hub (create/join) to group detail. */
data class GroupsOpenDetail(val groupId: String)

enum class GroupsHubFilter {
    ALL,
    MINE,
}
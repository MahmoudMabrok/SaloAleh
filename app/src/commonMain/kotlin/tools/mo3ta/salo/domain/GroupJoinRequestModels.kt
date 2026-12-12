package tools.mo3ta.salo.domain

import kotlinx.serialization.Serializable

@Serializable
data class GroupJoinRequest(
    val uid: String = "",
    val displayName: String = "",
    val countryCode: String = "",
    val requestedAtMillis: Long = 0L,
)

/** Viewer-side join-request state for a specific group detail screen. */
enum class GroupJoinRequestViewerState {
    /** Not eligible (already in a group or is a member). */
    Hidden,
    /** Can tap to request joining this group. */
    CanRequest,
    /** Request sent for this group. */
    Pending,
}

@Serializable
data class GroupJoinRequestContext(
    val viewerState: GroupJoinRequestViewerState = GroupJoinRequestViewerState.Hidden,
    val pendingRequests: List<GroupJoinRequest> = emptyList(),
)
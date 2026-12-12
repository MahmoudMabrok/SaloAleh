package tools.mo3ta.salo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tools.mo3ta.salo.data.groups.FriendGroups
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupJoinRequestContext
import tools.mo3ta.salo.domain.GroupJoinRequestViewerState
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupsException
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsFailure
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import tools.mo3ta.salo.domain.RoundScoreMaskGate
import tools.mo3ta.salo.domain.validateGroupNameInput

data class GroupsListUiState(
    val loading: Boolean = true,
    val groups: List<FriendGroupSummary> = emptyList(),
    val leaderboard: GroupsLeaderboardSnapshot = GroupsLeaderboardSnapshot(),
    val weeklyChampion: GroupWeeklyChampion? = null,
    val hubFilter: GroupsHubFilter = GroupsHubFilter.ALL,
    val myGroupIds: Set<String> = emptySet(),
    val error: GroupsFailure? = null,
    val showCreateDialog: Boolean = false,
    val showJoinDialog: Boolean = false,
    val draftName: String = "",
    val draftCode: String = "",
    val draftError: GroupsFailure? = null,
    val busy: Boolean = false,
    val toast: GroupsFailure? = null,
    val roundScoreMaskActive: Boolean = false,
    val pendingJoinRequestGroupId: String? = null,
)

data class GroupDetailUiState(
    val loading: Boolean = true,
    val detail: FriendGroupDetail? = null,
    val joinRequests: GroupJoinRequestContext = GroupJoinRequestContext(),
    val period: GroupLeaderboardPeriod = GroupLeaderboardPeriod.WEEK,
    val error: GroupsFailure? = null,
    val busy: Boolean = false,
    val showRenameDialog: Boolean = false,
    val renameDraft: String = "",
    val toast: GroupsFailure? = null,
    val roundScoreMaskActive: Boolean = false,
    val joinRequestNotice: GroupsJoinRequestNotice? = null,
)

enum class GroupsJoinRequestNotice {
    Sent,
    Cancelled,
    AcceptedMemberJoined,
}

class GroupsListViewModel(
    private val groups: FriendGroups,
    private val roundScoreMaskGate: RoundScoreMaskGate,
) : ViewModel() {

    private val _state = MutableStateFlow(GroupsListUiState())
    val state: StateFlow<GroupsListUiState> = _state.asStateFlow()

    private val _openDetail = MutableSharedFlow<GroupsOpenDetail>(extraBufferCapacity = 1)
    val openDetail: SharedFlow<GroupsOpenDetail> = _openDetail.asSharedFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val listResult = groups.loadMyGroups()
            val championResult = groups.loadWeeklyGroupChampion()
            val leaderboardResult = groups.loadGroupsLeaderboard()
            val mine = listResult.getOrElse { emptyList() }.map { it.id }.toSet()
            val champion = championResult.getOrNull()
            val snapshot = leaderboardResult.getOrElse { GroupsLeaderboardSnapshot() }
            val maskActive = roundScoreMaskGate.isActive()
            val pendingJoinGroupId = if (mine.isEmpty()) {
                groups.loadMyPendingJoinRequestGroupId().getOrNull()
            } else {
                null
            }
            listResult
                .onSuccess { list ->
                    _state.update {
                        it.copy(
                            loading = false,
                            groups = list,
                            myGroupIds = mine,
                            leaderboard = snapshot,
                            weeklyChampion = champion,
                            roundScoreMaskActive = maskActive,
                            pendingJoinRequestGroupId = pendingJoinGroupId,
                            error = null,
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            loading = false,
                            myGroupIds = mine,
                            leaderboard = snapshot,
                            weeklyChampion = champion,
                            roundScoreMaskActive = maskActive,
                            pendingJoinRequestGroupId = pendingJoinGroupId,
                            error = err.toFailure(),
                        )
                    }
                }
        }
    }

    fun setHubFilter(filter: GroupsHubFilter) {
        _state.update { it.copy(hubFilter = filter) }
    }

    fun openCreate() {
        _state.update { it.copy(showCreateDialog = true, draftName = "", draftError = null) }
    }

    fun openJoin() {
        _state.update { it.copy(showJoinDialog = true, draftCode = "", draftError = null) }
    }

    fun dismissDialogs() {
        _state.update {
            it.copy(showCreateDialog = false, showJoinDialog = false, draftError = null)
        }
    }

    fun onDraftNameChange(value: String) {
        _state.update { it.copy(draftName = value.take(32), draftError = null) }
    }

    fun onDraftCodeChange(value: String) {
        _state.update { it.copy(draftCode = value.uppercase().take(12), draftError = null) }
    }

    fun submitCreate() {
        val name = _state.value.draftName
        if (!validateGroupNameInput(name)) {
            _state.update { it.copy(draftError = GroupsFailure.Rejected) }
            return
        }
        _state.update { it.copy(busy = true, draftError = null) }
        viewModelScope.launch {
            groups.create(name)
                .onSuccess { created ->
                    _state.update {
                        it.copy(busy = false, showCreateDialog = false, draftName = "")
                    }
                    _openDetail.tryEmit(GroupsOpenDetail(created.id))
                    refresh()
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(busy = false, draftError = err.toFailure())
                    }
                }
        }
    }

    fun submitJoin() {
        _state.update { it.copy(busy = true, draftError = null) }
        viewModelScope.launch {
            groups.join(_state.value.draftCode)
                .onSuccess { joined ->
                    _state.update {
                        it.copy(busy = false, showJoinDialog = false, draftCode = "")
                    }
                    _openDetail.tryEmit(GroupsOpenDetail(joined.id))
                    refresh()
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(busy = false, draftError = err.toFailure())
                    }
                }
        }
    }

    fun dismissToast() {
        _state.update { it.copy(toast = null) }
    }

    /** Join from an invite deep link; emits [openDetail] on success. */
    fun joinFromInviteCode(code: String) {
        _state.update { it.copy(busy = true, toast = null) }
        viewModelScope.launch {
            groups.join(code)
                .onSuccess { joined ->
                    _state.update { it.copy(busy = false) }
                    _openDetail.tryEmit(GroupsOpenDetail(joined.id))
                    refresh()
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(busy = false, toast = err.toFailure())
                    }
                    refresh()
                }
        }
    }

    private fun Throwable.toFailure(): GroupsFailure =
        (this as? GroupsException)?.failure ?: GroupsFailure.Unavailable
}

class GroupDetailViewModel(
    private val groups: FriendGroups,
    private val roundScoreMaskGate: RoundScoreMaskGate,
    groupId: String,
) : ViewModel() {

    private val groupId = groupId
    private val _state = MutableStateFlow(GroupDetailUiState())
    val state: StateFlow<GroupDetailUiState> = _state.asStateFlow()

    init {
        load(GroupLeaderboardPeriod.WEEK)
    }

    fun load(period: GroupLeaderboardPeriod) {
        val maskActive = roundScoreMaskGate.isActive()
        _state.update { it.copy(loading = true, period = period, error = null, roundScoreMaskActive = maskActive) }
        viewModelScope.launch {
            val detailResult = groups.loadGroup(groupId, period)
            val joinResult = groups.loadJoinRequestContext(groupId)
            detailResult
                .onSuccess { detail ->
                    val joinCtx = joinResult.getOrElse { GroupJoinRequestContext() }
                    val wasPending = _state.value.joinRequests.viewerState == GroupJoinRequestViewerState.Pending
                    val notice = when {
                        detail.viewerIsMember && wasPending ->
                            GroupsJoinRequestNotice.AcceptedMemberJoined
                        else -> _state.value.joinRequestNotice
                    }
                    _state.update {
                        it.copy(
                            loading = false,
                            detail = detail,
                            joinRequests = joinCtx,
                            joinRequestNotice = notice,
                            error = null,
                            roundScoreMaskActive = roundScoreMaskGate.isActive(),
                        )
                    }
                }
                .onFailure { err ->
                    _state.update { it.copy(loading = false, error = err.toFailure()) }
                }
        }
    }

    fun refreshJoinRequests() {
        viewModelScope.launch {
            groups.loadJoinRequestContext(groupId)
                .onSuccess { ctx ->
                    _state.update { it.copy(joinRequests = ctx) }
                }
        }
    }

    fun submitJoinRequest() {
        _state.update { it.copy(busy = true, toast = null) }
        viewModelScope.launch {
            groups.submitJoinRequest(groupId)
                .onSuccess {
                    groups.loadJoinRequestContext(groupId)
                        .onSuccess { ctx ->
                            _state.update {
                                it.copy(
                                    busy = false,
                                    joinRequests = ctx,
                                    joinRequestNotice = GroupsJoinRequestNotice.Sent,
                                )
                            }
                        }
                }
                .onFailure { err ->
                    _state.update { it.copy(busy = false, toast = err.toFailure()) }
                }
        }
    }

    fun cancelJoinRequest() {
        _state.update { it.copy(busy = true, toast = null) }
        viewModelScope.launch {
            groups.cancelJoinRequest(groupId)
                .onSuccess {
                    groups.loadJoinRequestContext(groupId)
                        .onSuccess { ctx ->
                            _state.update {
                                it.copy(
                                    busy = false,
                                    joinRequests = ctx,
                                    joinRequestNotice = GroupsJoinRequestNotice.Cancelled,
                                )
                            }
                        }
                }
                .onFailure { err ->
                    _state.update { it.copy(busy = false, toast = err.toFailure()) }
                }
        }
    }

    fun acceptJoinRequest(requesterUid: String) {
        _state.update { it.copy(busy = true, toast = null) }
        viewModelScope.launch {
            groups.acceptJoinRequest(groupId, requesterUid)
                .onSuccess {
                    _state.update { it.copy(busy = false) }
                    load(_state.value.period)
                }
                .onFailure { err ->
                    _state.update { it.copy(busy = false, toast = err.toFailure()) }
                    refreshJoinRequests()
                }
        }
    }

    fun rejectJoinRequest(requesterUid: String) {
        _state.update { it.copy(busy = true, toast = null) }
        viewModelScope.launch {
            groups.rejectJoinRequest(groupId, requesterUid)
                .onSuccess {
                    _state.update { it.copy(busy = false) }
                    refreshJoinRequests()
                }
                .onFailure { err ->
                    _state.update { it.copy(busy = false, toast = err.toFailure()) }
                }
        }
    }

    fun dismissJoinRequestNotice() {
        _state.update { it.copy(joinRequestNotice = null) }
    }

    fun setPeriod(period: GroupLeaderboardPeriod) {
        if (period == _state.value.period && _state.value.detail != null) return
        load(period)
    }

    fun openRename() {
        val name = _state.value.detail?.name.orEmpty()
        _state.update { it.copy(showRenameDialog = true, renameDraft = name) }
    }

    fun dismissRename() {
        _state.update { it.copy(showRenameDialog = false) }
    }

    fun onRenameDraft(value: String) {
        _state.update { it.copy(renameDraft = value.take(32)) }
    }

    fun submitRename() {
        val name = _state.value.renameDraft
        if (!validateGroupNameInput(name)) {
            _state.update { it.copy(toast = GroupsFailure.Rejected) }
            return
        }
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            groups.rename(groupId, name)
                .onSuccess {
                    _state.update { it.copy(busy = false, showRenameDialog = false) }
                    load(_state.value.period)
                }
                .onFailure { err ->
                    _state.update { it.copy(busy = false, toast = err.toFailure()) }
                }
        }
    }

    fun leaveGroup(onLeft: () -> Unit) {
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            groups.leave(groupId)
                .onSuccess {
                    _state.update { it.copy(busy = false) }
                    onLeft()
                }
                .onFailure { err ->
                    _state.update { it.copy(busy = false, toast = err.toFailure()) }
                }
        }
    }

    fun deleteGroup(onDeleted: () -> Unit) {
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            groups.deleteGroup(groupId)
                .onSuccess {
                    _state.update { it.copy(busy = false) }
                    onDeleted()
                }
                .onFailure { err ->
                    _state.update { it.copy(busy = false, toast = err.toFailure()) }
                }
        }
    }

    fun removeMember(targetUid: String) {
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            groups.removeMember(groupId, targetUid)
                .onSuccess {
                    _state.update { it.copy(busy = false) }
                    load(_state.value.period)
                }
                .onFailure { err ->
                    _state.update { it.copy(busy = false, toast = err.toFailure()) }
                }
        }
    }

    fun dismissToast() {
        _state.update { it.copy(toast = null) }
    }

    private fun Throwable.toFailure(): GroupsFailure =
        (this as? GroupsException)?.failure ?: GroupsFailure.Unavailable
}

data class GroupsRankingUiState(
    val loading: Boolean = true,
    val snapshot: GroupsLeaderboardSnapshot = GroupsLeaderboardSnapshot(),
    val weeklyChampion: GroupWeeklyChampion? = null,
    val myGroupIds: Set<String> = emptySet(),
    val error: GroupsFailure? = null,
    val roundScoreMaskActive: Boolean = false,
)

class GroupsRankingViewModel(
    private val groups: FriendGroups,
    private val roundScoreMaskGate: RoundScoreMaskGate,
) : ViewModel() {

    private val _state = MutableStateFlow(GroupsRankingUiState())
    val state: StateFlow<GroupsRankingUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val mine = groups.loadMyGroups().getOrElse { emptyList() }.map { it.id }.toSet()
            val championResult = groups.loadWeeklyGroupChampion()
            val maskActive = roundScoreMaskGate.isActive()
            groups.loadGroupsLeaderboard()
                .onSuccess { snapshot ->
                    _state.update {
                        it.copy(
                            loading = false,
                            snapshot = snapshot,
                            weeklyChampion = championResult.getOrNull(),
                            myGroupIds = mine,
                            roundScoreMaskActive = maskActive,
                            error = null,
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            loading = false,
                            weeklyChampion = championResult.getOrNull(),
                            myGroupIds = mine,
                            roundScoreMaskActive = maskActive,
                            error = (err as? GroupsException)?.failure ?: GroupsFailure.Unavailable,
                        )
                    }
                }
        }
    }
}
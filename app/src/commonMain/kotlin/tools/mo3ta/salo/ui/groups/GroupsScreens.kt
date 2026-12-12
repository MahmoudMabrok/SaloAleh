package tools.mo3ta.salo.ui.groups

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import tools.mo3ta.salo.domain.GroupJoinRequest
import tools.mo3ta.salo.domain.GroupJoinRequestViewerState
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupsFailure
import tools.mo3ta.salo.presentation.GroupsJoinRequestNotice
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.*
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardEntry
import tools.mo3ta.salo.presentation.GroupDetailUiState
import tools.mo3ta.salo.presentation.GroupDetailViewModel
import tools.mo3ta.salo.presentation.GroupsHubFilter
import tools.mo3ta.salo.presentation.GroupsListViewModel
import tools.mo3ta.salo.presentation.GroupsRankingUiState
import tools.mo3ta.salo.presentation.GroupsRankingViewModel
import tools.mo3ta.salo.domain.GroupInviteLink
import tools.mo3ta.salo.domain.maskRoundCompetitionAggregateTotal
import tools.mo3ta.salo.domain.maskRoundCompetitionScore
import tools.mo3ta.salo.domain.masksDuringRoundScoreHide
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.components.RoundScoreMaskBanner
import tools.mo3ta.salo.ui.components.RoundWeekScoreText
import tools.mo3ta.salo.ui.components.SupporterRowSurface
import tools.mo3ta.salo.ui.components.supporterRowHighlight
import tools.mo3ta.salo.ui.copyToClipboard
import tools.mo3ta.salo.ui.formatDisplayScoreGrouped
import tools.mo3ta.salo.ui.shareText

private val GroupsNavy = Color(0xFF09142B)
private val GroupsGold = Color(0xFFD4AF37)
private val GroupsCard = Color(0xFF132545)
private val GroupsMuted = Color(0xFF9FAFC9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsListScreen(
    onBack: () -> Unit,
    onOpenGroup: (String) -> Unit,
    pendingInviteCode: String? = null,
    onPendingInviteHandled: () -> Unit = {},
    viewModel: GroupsListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.refresh() }

    LaunchedEffect(Unit) {
        viewModel.openDetail.collect { event ->
            onOpenGroup(event.groupId)
        }
    }

    LaunchedEffect(pendingInviteCode) {
        val code = pendingInviteCode?.trim()?.uppercase() ?: return@LaunchedEffect
        onPendingInviteHandled()
        viewModel.joinFromInviteCode(code)
    }

    GroupsListContent(
        state = state,
        onBack = onBack,
        onOpenGroup = onOpenGroup,
        onRefresh = viewModel::refresh,
        onCreate = viewModel::openCreate,
        onJoin = viewModel::openJoin,
        onDismissDialogs = viewModel::dismissDialogs,
        onDraftName = viewModel::onDraftNameChange,
        onDraftCode = viewModel::onDraftCodeChange,
        onSubmitCreate = viewModel::submitCreate,
        onSubmitJoin = viewModel::submitJoin,
        onHubFilter = viewModel::setHubFilter,
        onDismissToast = viewModel::dismissToast,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GroupsListContent(
    state: tools.mo3ta.salo.presentation.GroupsListUiState,
    onBack: () -> Unit,
    onOpenGroup: (String) -> Unit,
    onRefresh: () -> Unit,
    onCreate: () -> Unit,
    onJoin: () -> Unit,
    onDismissDialogs: () -> Unit,
    onDraftName: (String) -> Unit,
    onDraftCode: (String) -> Unit,
    onSubmitCreate: () -> Unit,
    onSubmitJoin: () -> Unit,
    onHubFilter: (GroupsHubFilter) -> Unit,
    onDismissToast: () -> Unit = {},
) {
    Scaffold(
        modifier = Modifier.testTag("groups_list_screen"),
        containerColor = GroupsNavy,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.groups_title),
                        color = MohamedLoversPalette.GoldGlow,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.mohamed_lovers_back_cd),
                            tint = MohamedLoversPalette.GoldGlow,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GroupsNavy),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = stringResource(Res.string.groups_subtitle),
                color = GroupsMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(12.dp))
            if (state.myGroupIds.isEmpty() && !state.loading) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onCreate,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MohamedLoversPalette.GoldHighlight.copy(alpha = 0.9f),
                            contentColor = GroupsNavy,
                        ),
                    ) {
                        Icon(Icons.Default.GroupAdd, null, modifier = Modifier.size(18.dp))
                        Text(stringResource(Res.string.groups_create_button))
                    }
                    OutlinedButton(onClick = onJoin) {
                        Text(stringResource(Res.string.groups_join_button), color = GroupsGold)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            state.weeklyChampion?.let { champion ->
                GroupsWeeklyChampionCard(
                    champion = champion,
                    roundScoreMaskActive = state.roundScoreMaskActive,
                )
                Spacer(Modifier.height(12.dp))
            }
            Text(
                text = stringResource(Res.string.groups_ranking_round_subtitle),
                color = GroupsMuted,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.hubFilter == GroupsHubFilter.ALL,
                    onClick = { onHubFilter(GroupsHubFilter.ALL) },
                    label = { Text(stringResource(Res.string.groups_filter_all)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GroupsGold.copy(alpha = 0.2f),
                        selectedLabelColor = GroupsGold,
                        labelColor = GroupsMuted,
                    ),
                )
                FilterChip(
                    selected = state.hubFilter == GroupsHubFilter.MINE,
                    onClick = { onHubFilter(GroupsHubFilter.MINE) },
                    label = { Text(stringResource(Res.string.groups_filter_mine)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GroupsGold.copy(alpha = 0.2f),
                        selectedLabelColor = GroupsGold,
                        labelColor = GroupsMuted,
                    ),
                )
            }
            if (state.roundScoreMaskActive) {
                RoundScoreMaskBanner()
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(12.dp))
            val visibleEntries = when (state.hubFilter) {
                GroupsHubFilter.ALL -> state.leaderboard.entries
                GroupsHubFilter.MINE -> state.leaderboard.entries.filter { it.groupId in state.myGroupIds }
            }
            when {
                state.loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = GroupsGold,
                    )
                }
                state.hubFilter == GroupsHubFilter.MINE && state.myGroupIds.isEmpty() -> {
                    GroupsEmptyState(modifier = Modifier.testTag("groups_empty_state"))
                }
                visibleEntries.isEmpty() -> {
                    if (state.hubFilter == GroupsHubFilter.ALL && state.leaderboard.entries.isEmpty()) {
                        GroupsEmptyState(modifier = Modifier.testTag("groups_empty_state"))
                    } else {
                        Text(
                            stringResource(Res.string.groups_filter_mine_empty),
                            color = GroupsMuted,
                            fontSize = 13.sp,
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f, fill = false),
                    ) {
                        items(visibleEntries, key = { it.groupId }) { entry ->
                            GroupGlobalRankingRow(
                                entry = entry,
                                isMine = entry.groupId in state.myGroupIds,
                                roundScoreMaskActive = state.roundScoreMaskActive,
                                joinPendingForThisGroup = state.pendingJoinRequestGroupId == entry.groupId,
                                onClick = { onOpenGroup(entry.groupId) },
                            )
                        }
                    }
                }
            }
            state.toast?.let { failure ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = groupsErrorMessage(failure),
                    color = Color(0xFFFF8A80),
                    fontSize = 12.sp,
                )
            }
            state.error?.let { failure ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = groupsErrorMessage(failure),
                    color = Color(0xFFFF8A80),
                    fontSize = 12.sp,
                )
            }
        }
    }

    if (state.showCreateDialog) {
        GroupNameDialog(
            title = stringResource(Res.string.groups_create_dialog_title),
            value = state.draftName,
            busy = state.busy,
            error = state.draftError,
            onChange = onDraftName,
            onDismiss = onDismissDialogs,
            onConfirm = onSubmitCreate,
        )
    }
    if (state.showJoinDialog) {
        AlertDialog(
            onDismissRequest = onDismissDialogs,
            containerColor = GroupsCard,
            title = {
                Text(stringResource(Res.string.groups_join_dialog_title), color = GroupsGold)
            },
            text = {
                OutlinedTextField(
                    value = state.draftCode,
                    onValueChange = onDraftCode,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(Res.string.groups_invite_code_label)) },
                    colors = groupsFieldColors(),
                )
                state.draftError?.let {
                    Text(groupsErrorMessage(it), color = Color(0xFFFF8A80), fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = onSubmitJoin, enabled = !state.busy) {
                    Text(stringResource(Res.string.groups_join_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDialogs) {
                    Text(stringResource(Res.string.weekly_goal_cancel))
                }
            },
        )
    }
}

@Composable
private fun GroupsEmptyState(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = GroupsCard,
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                stringResource(Res.string.groups_empty_title),
                color = GroupsGold,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(Res.string.groups_empty_body),
                color = GroupsMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun GroupSummaryCard(
    group: tools.mo3ta.salo.domain.FriendGroupSummary,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = GroupsCard,
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    group.name,
                    modifier = Modifier.weight(1f),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
                if (group.championWins > 0) {
                    Text(
                        stringResource(Res.string.groups_champion_mark),
                        fontSize = 14.sp,
                    )
                }
                if (group.isOwner) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = GroupsGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            stringResource(Res.string.groups_owner_badge),
                            color = GroupsGold,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(
                    Res.string.groups_members_and_today,
                    formatDisplayScoreGrouped(group.memberCount.toLong()),
                    formatDisplayScoreGrouped(group.totals.today.toLong()),
                ),
                color = GroupsMuted,
                fontSize = 12.sp,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    groupId: String,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
) {
    key(groupId) {
        // Koin keys ViewModels by class in one ViewModelStoreOwner; without `key` the first opened
        // group id wins even when navigation passes a different groupId (Compose `key` is not enough).
        val viewModel: GroupDetailViewModel = koinViewModel(key = groupId) { parametersOf(groupId) }
        GroupDetailScreenContent(
            groupId = groupId,
            onBack = onBack,
            onDeleted = onDeleted,
            viewModel = viewModel,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupDetailScreenContent(
    groupId: String,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: GroupDetailViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val detail = state.detail

    Scaffold(
        modifier = Modifier.testTag("group_detail_screen"),
        containerColor = GroupsNavy,
        topBar = { GroupDetailTopBar(groupId = groupId, detail = detail, onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            if (state.loading && detail == null) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = GroupsGold,
                )
                return@Column
            }
            detail ?: return@Column
            GroupDetailBody(
                state = state,
                onPeriod = viewModel::setPeriod,
                onRemoveMember = viewModel::removeMember,
                onRename = viewModel::openRename,
                onLeave = { viewModel.leaveGroup(onDeleted) },
                onDelete = { viewModel.deleteGroup(onDeleted) },
                onRequestJoin = viewModel::submitJoinRequest,
                onCancelJoinRequest = viewModel::cancelJoinRequest,
                onAcceptJoinRequest = viewModel::acceptJoinRequest,
                onRejectJoinRequest = viewModel::rejectJoinRequest,
            )
            state.joinRequestNotice?.let { notice ->
                val message = when (notice) {
                    GroupsJoinRequestNotice.Sent ->
                        stringResource(Res.string.groups_request_join_sent)
                    GroupsJoinRequestNotice.Cancelled ->
                        stringResource(Res.string.groups_join_request_cancelled_toast)
                    GroupsJoinRequestNotice.AcceptedMemberJoined ->
                        stringResource(Res.string.groups_join_request_accepted_toast)
                }
                Spacer(Modifier.height(8.dp))
                Text(message, color = GroupsGold, fontSize = 12.sp)
            }
            state.toast?.let { failure ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = groupsErrorMessage(failure),
                    color = Color(0xFFFF8A80),
                    fontSize = 12.sp,
                )
            }
        }
    }

    if (state.showRenameDialog) {
        GroupNameDialog(
            title = stringResource(Res.string.groups_rename_title),
            value = state.renameDraft,
            busy = state.busy,
            error = state.toast,
            onChange = viewModel::onRenameDraft,
            onDismiss = viewModel::dismissRename,
            onConfirm = viewModel::submitRename,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GroupDetailPreviewBody(
    state: GroupDetailUiState,
    onBack: () -> Unit = {},
) {
    val detail = state.detail ?: return
    Scaffold(
        modifier = Modifier.testTag("group_detail_screen"),
        containerColor = GroupsNavy,
        topBar = {
            GroupDetailTopBar(
                groupId = detail.id,
                detail = detail,
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            GroupDetailBody(
                state = state,
                onPeriod = {},
                onRemoveMember = {},
                onRename = {},
                onLeave = {},
                onDelete = {},
                onRequestJoin = {},
                onCancelJoinRequest = {},
                onAcceptJoinRequest = {},
                onRejectJoinRequest = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupDetailTopBar(
    groupId: String,
    detail: tools.mo3ta.salo.domain.FriendGroupDetail?,
    onBack: () -> Unit,
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    detail?.name ?: stringResource(Res.string.groups_title),
                    color = MohamedLoversPalette.GoldGlow,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("group_detail_title_$groupId"),
                )
                detail?.let {
                    Text(
                        stringResource(
                            Res.string.groups_member_count_subtitle,
                            formatDisplayScoreGrouped(it.memberCount.toLong()),
                        ),
                        color = GroupsMuted,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("group_detail_back"),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.mohamed_lovers_back_cd),
                    tint = MohamedLoversPalette.GoldGlow,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = GroupsNavy),
    )
}

@Composable
private fun GroupDetailBody(
    state: GroupDetailUiState,
    onPeriod: (GroupLeaderboardPeriod) -> Unit,
    onRemoveMember: (String) -> Unit,
    onRename: () -> Unit,
    onLeave: () -> Unit,
    onDelete: () -> Unit,
    onRequestJoin: () -> Unit,
    onCancelJoinRequest: () -> Unit,
    onAcceptJoinRequest: (String) -> Unit,
    onRejectJoinRequest: (String) -> Unit,
) {
    val detail = state.detail ?: return
    when (state.joinRequests.viewerState) {
        GroupJoinRequestViewerState.CanRequest -> {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onRequestJoin,
                enabled = !state.busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("group_request_join_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GroupsGold,
                    contentColor = GroupsNavy,
                ),
            ) {
                Text(stringResource(Res.string.groups_request_join), fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(8.dp))
        }
        GroupJoinRequestViewerState.Pending -> {
            GroupJoinPendingCard(
                busy = state.busy,
                onCancel = onCancelJoinRequest,
            )
            Spacer(Modifier.height(8.dp))
        }
        GroupJoinRequestViewerState.Hidden -> Unit
    }
    if (detail.isOwner) {
        JoinRequestsOwnerSection(
            requests = state.joinRequests.pendingRequests,
            busy = state.busy,
            onAccept = onAcceptJoinRequest,
            onReject = onRejectJoinRequest,
        )
        Spacer(Modifier.height(8.dp))
    }
    PeriodChips(period = state.period, onSelect = onPeriod)
    if (state.roundScoreMaskActive && state.period.masksDuringRoundScoreHide()) {
        RoundScoreMaskBanner()
        Spacer(Modifier.height(8.dp))
    }
    GroupStatsUpdatedLine(detail.statsUpdatedAtMillis)
    Spacer(Modifier.height(8.dp))
    GroupTotalsRow(
        detail = detail,
        period = state.period,
        roundScoreMaskActive = state.roundScoreMaskActive,
    )
    Spacer(Modifier.height(8.dp))
    if (detail.viewerIsMember) {
        InviteRow(code = detail.inviteCode, inviteUrl = detail.inviteUrl)
        Spacer(Modifier.height(12.dp))
    }
    Text(
        stringResource(Res.string.groups_leaderboard_title),
        color = GroupsGold,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(8.dp))
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("group_detail_members_list"),
    ) {
        items(detail.members, key = { it.uid }) { member ->
            val isViewer = member.uid == detail.viewerUid
            MemberRow(
                member = member,
                period = state.period,
                isViewer = isViewer,
                roundScoreMaskActive = state.roundScoreMaskActive,
                canRemove = detail.isOwner && !member.isOwner && !isViewer,
                onRemove = { onRemoveMember(member.uid) },
            )
        }
    }
    if (detail.viewerIsMember) {
        Spacer(Modifier.height(12.dp))
        GroupActions(
            isOwner = detail.isOwner,
            busy = state.busy,
            onRename = onRename,
            onLeave = onLeave,
            onDelete = onDelete,
        )
    }
}

@Composable
private fun GroupJoinPendingCard(busy: Boolean, onCancel: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("group_join_pending_card"),
        shape = RoundedCornerShape(14.dp),
        color = GroupsCard,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                stringResource(Res.string.groups_request_join_sent),
                color = GroupsGold,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(Res.string.groups_request_join_pending_hint),
                color = GroupsMuted,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onCancel,
                enabled = !busy,
                modifier = Modifier.testTag("group_cancel_join_request"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GroupsGold),
            ) {
                Text(stringResource(Res.string.groups_request_join_cancel))
            }
        }
    }
}

@Composable
private fun JoinRequestsOwnerSection(
    requests: List<GroupJoinRequest>,
    busy: Boolean,
    onAccept: (String) -> Unit,
    onReject: (String) -> Unit,
) {
  val count = requests.size
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("group_join_requests_section"),
        shape = RoundedCornerShape(14.dp),
        color = GroupsCard,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            BadgedBox(
                badge = {
                    if (count > 0) {
                        Badge(containerColor = Color(0xFFE53935)) {
                            Text(formatDisplayScoreGrouped(count.toLong()), fontSize = 10.sp)
                        }
                    }
                },
            ) {
                Text(
                    stringResource(Res.string.groups_join_requests_title),
                    color = GroupsGold,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(end = if (count > 0) 12.dp else 0.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            if (requests.isEmpty()) {
                Text(
                    stringResource(Res.string.groups_join_requests_empty),
                    color = GroupsMuted,
                    fontSize = 12.sp,
                )
            } else {
                requests.forEach { request ->
                    JoinRequestRow(
                        request = request,
                        busy = busy,
                        onAccept = { onAccept(request.uid) },
                        onReject = { onReject(request.uid) },
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun JoinRequestRow(
    request: GroupJoinRequest,
    busy: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
) {
    val flag = request.countryCode.takeIf { it.length == 2 }?.let { " ${it.uppercase()}" }.orEmpty()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("group_join_request_${request.uid.takeLast(6)}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text("${request.displayName}$flag", color = Color.White, fontWeight = FontWeight.Medium)
        }
        TextButton(onClick = onReject, enabled = !busy) {
            Text(stringResource(Res.string.groups_join_requests_reject), color = GroupsMuted)
        }
        Button(
            onClick = onAccept,
            enabled = !busy,
            colors = ButtonDefaults.buttonColors(
                containerColor = GroupsGold,
                contentColor = GroupsNavy,
            ),
        ) {
            Text(stringResource(Res.string.groups_join_requests_accept))
        }
    }
}

@Composable
private fun GroupStatsUpdatedLine(updatedAtMillis: Long?) {
    if (updatedAtMillis == null || updatedAtMillis <= 0L) return
    val label = remember(updatedAtMillis) {
        val local = Instant.fromEpochMilliseconds(updatedAtMillis)
            .toLocalDateTime(TimeZone.of("Africa/Cairo"))
        val hour = local.hour.toString().padStart(2, '0')
        val minute = local.minute.toString().padStart(2, '0')
        "${local.date} $hour:$minute"
    }
    Text(
        text = stringResource(Res.string.groups_stats_updated, label),
        color = GroupsMuted,
        fontSize = 11.sp,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun PeriodChips(period: GroupLeaderboardPeriod, onSelect: (GroupLeaderboardPeriod) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GroupLeaderboardPeriod.detailTabs.forEach { p ->
            FilterChip(
                selected = period == p,
                onClick = { onSelect(p) },
                modifier = Modifier.testTag("group_detail_period_${p.wire}"),
                label = { Text(periodLabel(p)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GroupsGold.copy(alpha = 0.2f),
                    selectedLabelColor = GroupsGold,
                    labelColor = GroupsMuted,
                ),
            )
        }
    }
}

@Composable
private fun periodLabel(period: GroupLeaderboardPeriod): String = when (period) {
    GroupLeaderboardPeriod.TODAY -> stringResource(Res.string.groups_period_today)
    GroupLeaderboardPeriod.WEEK -> stringResource(Res.string.groups_period_week)
    GroupLeaderboardPeriod.ALL_TIME -> stringResource(Res.string.groups_period_alltime)
}

@Composable
private fun GroupTotalsRow(
    detail: tools.mo3ta.salo.domain.FriendGroupDetail,
    period: GroupLeaderboardPeriod,
    roundScoreMaskActive: Boolean,
) {
    val total = when (period) {
        GroupLeaderboardPeriod.TODAY -> detail.totals.today
        GroupLeaderboardPeriod.WEEK -> detail.totals.week
        GroupLeaderboardPeriod.ALL_TIME -> detail.totals.allTime
    }
    val maskTotal = maskRoundCompetitionAggregateTotal(roundScoreMaskActive, period)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = GroupsCard,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                stringResource(Res.string.groups_total_label),
                color = GroupsMuted,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(4.dp))
            RoundWeekScoreText(
                scoreText = formatDisplayScoreGrouped(total.toLong()),
                masked = maskTotal,
                modifier = Modifier.testTag("group_detail_total"),
                style = TextStyle(
                    fontFamily = MohamedLoversFonts.display,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MohamedLoversPalette.GoldHighlight,
            )
            if (period == GroupLeaderboardPeriod.WEEK) {
                val rank = detail.weekRank
                val among = detail.weekRankAmong
                if (rank != null && among != null && among > 0) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(
                            Res.string.groups_total_rank_line,
                            formatDisplayScoreGrouped(rank.toLong()),
                            formatDisplayScoreGrouped(among.toLong()),
                        ),
                        color = MohamedLoversPalette.GoldHighlight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (detail.championWins > 0) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(stringResource(Res.string.groups_champion_mark), fontSize = 16.sp)
                        Text(
                            stringResource(
                                Res.string.groups_champion_wins,
                                formatDisplayScoreGrouped(detail.championWins.toLong()),
                            ),
                            color = GroupsGold,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InviteRow(code: String, inviteUrl: String) {
    val deepLink = inviteUrl.ifBlank { GroupInviteLink.webUrl(code) }
    val storeLink = GroupInviteLink.playStoreUrl(code)
    val shareMessage = stringResource(Res.string.groups_share_message, code, deepLink, storeLink)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("group_invite_row"),
        shape = RoundedCornerShape(14.dp),
        color = GroupsCard,
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(Res.string.groups_invite_code_label),
                    color = GroupsMuted,
                    fontSize = 11.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = code,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 6.sp,
                )
            }
            IconButton(onClick = { copyToClipboard(code) }) {
                Icon(
                    Icons.Default.ContentCopy,
                    contentDescription = stringResource(Res.string.groups_copy_invite_cd),
                    tint = GroupsGold,
                )
            }
            IconButton(onClick = { shareText(shareMessage) }) {
                Icon(Icons.Default.Share, contentDescription = null, tint = GroupsGold)
            }
        }
    }
}

@Composable
private fun MemberRow(
    member: tools.mo3ta.salo.domain.FriendGroupMemberRow,
    period: GroupLeaderboardPeriod,
    isViewer: Boolean,
    roundScoreMaskActive: Boolean,
    canRemove: Boolean,
    onRemove: () -> Unit,
) {
    val score = member.score(period)
    val maskScore = maskRoundCompetitionScore(
        roundScoreMaskActive,
        period,
        isViewer,
    )
    val rowShape = RoundedCornerShape(12.dp)
    val rankColor = when (member.rank) {
        1 -> MohamedLoversPalette.GoldHighlight
        2 -> MohamedLoversPalette.RankSilver
        3 -> MohamedLoversPalette.RankBronze
        else -> MohamedLoversPalette.GoldGlow.copy(alpha = 0.45f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .supporterRowHighlight(
                shape = rowShape,
                isSupporter = false,
                isCurrentUser = isViewer,
                currentUserFill = MohamedLoversPalette.GoldBase.copy(alpha = 0.1f),
                currentUserBorder = MohamedLoversPalette.GoldHighlight.copy(alpha = 0.65f),
                surface = SupporterRowSurface.Dark,
                borderWidth = 1.5.dp,
            )
            .background(if (isViewer) Color.Transparent else GroupsCard)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GroupMemberRankSlot(rank = member.rank, rankColor = rankColor, isViewer = isViewer)
        Column(Modifier.weight(1f)) {
            Text(member.displayName, color = Color.White, fontWeight = FontWeight.Medium)
            if (member.isOwner) {
                Text(
                    stringResource(Res.string.groups_owner_badge),
                    color = GroupsMuted,
                    fontSize = 10.sp,
                )
            }
        }
        Box(Modifier.testTag("group_detail_member_score_${member.uid}")) {
            RoundWeekScoreText(
                scoreText = formatDisplayScoreGrouped(score.toLong()),
                masked = maskScore,
                style = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                color = GroupsGold,
            )
        }
        if (canRemove) {
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.PersonRemove, null, tint = Color(0xFFFF8A80))
            }
        }
    }
}

@Composable
private fun GroupMemberRankSlot(rank: Int, rankColor: Color, isViewer: Boolean) {
    val medal = when (rank) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> null
    }
    Column(
        modifier = Modifier.widthIn(min = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (medal != null) {
            Text(text = medal, fontSize = 20.sp)
        } else {
            Text(
                text = formatDisplayScoreGrouped(rank.toLong()),
                style = TextStyle(
                    fontFamily = MohamedLoversFonts.display,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W700,
                ),
                color = if (isViewer) MohamedLoversPalette.GoldHighlight else rankColor,
            )
        }
    }
}

@Composable
private fun GroupActions(
    isOwner: Boolean,
    busy: Boolean,
    onRename: () -> Unit,
    onLeave: () -> Unit,
    onDelete: () -> Unit,
) {
    if (isOwner) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("group_detail_actions"),
        ) {
            OutlinedButton(onClick = onRename, enabled = !busy) {
                Text(stringResource(Res.string.groups_rename_title), color = GroupsGold)
            }
            OutlinedButton(onClick = onDelete, enabled = !busy) {
                Icon(Icons.Default.Delete, null, tint = Color(0xFFFF8A80), modifier = Modifier.size(16.dp))
                Text(stringResource(Res.string.groups_delete_button), color = Color(0xFFFF8A80))
            }
        }
    } else {
        OutlinedButton(
            onClick = onLeave,
            enabled = !busy,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("group_detail_actions"),
        ) {
            Text(stringResource(Res.string.groups_leave_button), color = GroupsGold)
        }
    }
}

@Composable
private fun GroupNameDialog(
    title: String,
    value: String,
    busy: Boolean,
    error: GroupsFailure?,
    onChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GroupsCard,
        title = { Text(title, color = GroupsGold) },
        text = {
            Column {
                OutlinedTextField(
                    value = value,
                    onValueChange = onChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(Res.string.groups_name_label)) },
                    colors = groupsFieldColors(),
                )
                error?.let {
                    Text(groupsErrorMessage(it), color = Color(0xFFFF8A80), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !busy) {
                Text(stringResource(Res.string.groups_action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.weekly_goal_cancel))
            }
        },
    )
}

/** Robolectric screenshots: same fields/actions as the create dialog, without [AlertDialog] idle issues. */
@Composable
internal fun GroupsCreateDialogPreview(
    draftName: String = "أهل الصلاة",
) {
    GroupsDialogCardPreview(
        title = stringResource(Res.string.groups_create_dialog_title),
        confirmLabel = stringResource(Res.string.groups_action_save),
    ) {
        OutlinedTextField(
            value = draftName,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(Res.string.groups_name_label)) },
            colors = groupsFieldColors(),
        )
    }
}

/** Robolectric screenshots: join-by-code dialog body. */
@Composable
internal fun GroupsJoinDialogPreview(
    draftCode: String = "ABCDEFGH",
) {
    GroupsDialogCardPreview(
        title = stringResource(Res.string.groups_join_dialog_title),
        confirmLabel = stringResource(Res.string.groups_join_confirm),
    ) {
        OutlinedTextField(
            value = draftCode,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(Res.string.groups_invite_code_label)) },
            colors = groupsFieldColors(),
        )
    }
}

@Composable
private fun GroupsDialogCardPreview(
    title: String,
    confirmLabel: String,
    fields: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GroupsNavy.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            shape = RoundedCornerShape(20.dp),
            color = GroupsCard,
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(title, color = GroupsGold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(14.dp))
                fields()
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = {}) {
                        Text(stringResource(Res.string.weekly_goal_cancel), color = GroupsMuted)
                    }
                    TextButton(onClick = {}) {
                        Text(confirmLabel, color = GroupsGold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsRankingScreen(
    onBack: () -> Unit,
    viewModel: GroupsRankingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GroupsRankingContent(state = state, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GroupsRankingContent(
    state: GroupsRankingUiState,
    onBack: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.testTag("groups_ranking_screen"),
        containerColor = GroupsNavy,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            stringResource(Res.string.groups_ranking_title),
                            color = MohamedLoversPalette.GoldGlow,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            stringResource(Res.string.groups_ranking_round_subtitle),
                            color = GroupsMuted,
                            fontSize = 12.sp,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.mohamed_lovers_back_cd),
                            tint = MohamedLoversPalette.GoldGlow,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GroupsNavy),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            state.weeklyChampion?.let { champion ->
                GroupsWeeklyChampionCard(
                    champion = champion,
                    roundScoreMaskActive = state.roundScoreMaskActive,
                )
                Spacer(Modifier.height(10.dp))
            }
            state.snapshot.updatedAtMillis?.let { GroupStatsUpdatedLine(it) }
            Spacer(Modifier.height(8.dp))
            when {
                state.loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = GroupsGold,
                    )
                }
                state.snapshot.entries.isEmpty() -> {
                    Text(stringResource(Res.string.groups_empty_title), color = GroupsMuted)
                }
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.snapshot.entries, key = { it.groupId }) { entry ->
                            GroupGlobalRankingRow(
                                entry = entry,
                                isMine = entry.groupId in state.myGroupIds,
                                roundScoreMaskActive = state.roundScoreMaskActive,
                            )
                        }
                    }
                }
            }
            state.error?.let {
                Text(groupsErrorMessage(it), color = Color(0xFFFF8A80), fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GroupsRankingPreviewBody(state: GroupsRankingUiState) {
    GroupsRankingContent(state = state, onBack = {})
}

@Composable
private fun GroupsWeeklyChampionCard(
    champion: GroupWeeklyChampion,
    roundScoreMaskActive: Boolean = false,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = GroupsCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, GroupsGold.copy(alpha = 0.45f)),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(Res.string.groups_champion_mark), fontSize = 28.sp)
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(Res.string.groups_week_champion_title),
                    color = GroupsGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
                val totalLabel = if (roundScoreMaskActive) {
                    stringResource(Res.string.mohamed_lovers_round_score_hidden)
                } else {
                    formatDisplayScoreGrouped(champion.total.toLong())
                }
                Text(
                    stringResource(
                        Res.string.groups_week_champion_body,
                        champion.winnerName,
                        totalLabel,
                        formatDisplayScoreGrouped(champion.memberCount.toLong()),
                    ),
                    color = Color.White,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun GroupGlobalRankingRow(
    entry: GroupsLeaderboardEntry,
    isMine: Boolean,
    roundScoreMaskActive: Boolean = false,
    joinPendingForThisGroup: Boolean = false,
    onClick: () -> Unit = {},
) {
    val maskScore = roundScoreMaskActive
    val rowShape = RoundedCornerShape(12.dp)
    val rankColor = when (entry.rank) {
        1 -> MohamedLoversPalette.GoldHighlight
        2 -> MohamedLoversPalette.RankSilver
        3 -> MohamedLoversPalette.RankBronze
        else -> MohamedLoversPalette.GoldGlow.copy(alpha = 0.45f)
    }
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag("groups_hub_row_${entry.groupId}"),
        shape = rowShape,
        color = if (isMine) Color.Transparent else GroupsCard,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(rowShape)
                .supporterRowHighlight(
                    shape = rowShape,
                    isSupporter = false,
                    isCurrentUser = isMine,
                    currentUserFill = MohamedLoversPalette.GoldBase.copy(alpha = 0.1f),
                    currentUserBorder = MohamedLoversPalette.GoldHighlight.copy(alpha = 0.65f),
                    surface = SupporterRowSurface.Dark,
                    borderWidth = 1.5.dp,
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
        GroupMemberRankSlot(rank = entry.rank, rankColor = rankColor, isViewer = isMine)
        Column(Modifier.weight(1f)) {
            Text(entry.name, color = Color.White, fontWeight = FontWeight.Medium)
            Text(
                stringResource(
                    Res.string.groups_ranking_members,
                    formatDisplayScoreGrouped(entry.memberCount.toLong()),
                ),
                color = GroupsMuted,
                fontSize = 11.sp,
            )
            if (joinPendingForThisGroup) {
                Text(
                    stringResource(Res.string.groups_hub_join_pending_badge),
                    color = GroupsGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            RoundWeekScoreText(
                scoreText = formatDisplayScoreGrouped(entry.total.toLong()),
                masked = maskScore,
                modifier = Modifier.testTag("groups_hub_row_score_${entry.groupId}"),
                style = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                color = GroupsGold,
            )
            Text(
                stringResource(Res.string.groups_hub_score_period),
                color = GroupsMuted,
                fontSize = 10.sp,
            )
        }
        }
    }
}

@Composable
private fun groupsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GroupsGold,
    unfocusedBorderColor = GroupsMuted.copy(alpha = 0.4f),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = GroupsGold,
)

@Composable
private fun groupsErrorMessage(failure: GroupsFailure): String = when (failure) {
    GroupsFailure.NotConfigured -> stringResource(Res.string.groups_error_not_configured)
    GroupsFailure.Unavailable -> stringResource(Res.string.groups_error_unavailable)
    GroupsFailure.Rejected -> stringResource(Res.string.groups_error_rejected)
    GroupsFailure.NotFound -> stringResource(Res.string.groups_error_not_found)
    GroupsFailure.Forbidden -> stringResource(Res.string.groups_error_forbidden)
    GroupsFailure.GroupLimit -> stringResource(Res.string.groups_error_group_limit)
    GroupsFailure.MemberLimit -> stringResource(Res.string.groups_error_member_limit)
    GroupsFailure.OwnerMustDelete -> stringResource(Res.string.groups_error_owner_leave)
    GroupsFailure.RateLimited -> stringResource(Res.string.groups_error_rate_limited)
    GroupsFailure.JoinRequestStale -> stringResource(Res.string.groups_error_join_request_stale)
    GroupsFailure.PendingJoinElsewhere -> stringResource(Res.string.groups_error_pending_join_elsewhere)
}
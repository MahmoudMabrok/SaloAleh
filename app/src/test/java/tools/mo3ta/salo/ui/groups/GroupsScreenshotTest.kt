package tools.mo3ta.salo.ui.groups

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.GroupJoinRequest
import tools.mo3ta.salo.domain.GroupJoinRequestContext
import tools.mo3ta.salo.domain.GroupJoinRequestViewerState
import tools.mo3ta.salo.domain.FriendGroupMemberRow
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.GroupsLeaderboardEntry
import tools.mo3ta.salo.presentation.GroupDetailUiState
import tools.mo3ta.salo.presentation.GroupsHubFilter
import tools.mo3ta.salo.presentation.GroupsListUiState
import tools.mo3ta.salo.presentation.GroupsRankingUiState
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.ui.ChallengesHubShortcutChips
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class GroupsScreenshotTest {

    private val sampleGroup = FriendGroupSummary(
        id = "g1",
        name = "أهل الصلاة",
        inviteCode = "ABCDEFGH",
        memberCount = 4,
        isOwner = true,
        totals = GroupTotals(today = 320, week = 4_200, allTime = 98_000),
        weekRank = 2,
        championWins = 1,
    )

    private val sampleDetail = FriendGroupDetail(
        id = "g1",
        name = "أهل الصلاة",
        inviteCode = "ABCDEFGH",
        memberCount = 4,
        isOwner = true,
        totals = GroupTotals(today = 830, week = 12_400, allTime = 245_000),
        viewerUid = "aa",
        period = GroupLeaderboardPeriod.TODAY.wire,
        inviteUrl = "https://play.google.com/store/apps/details?id=tools.mo3ta.salo&invite=ABCDEFGH",
        statsUpdatedAtMillis = 1_732_000_000_000L,
        weekRank = 2,
        weekRankAmong = 4,
        championWins = 1,
        members = listOf(
            FriendGroupMemberRow("1", "أحمد", isOwner = true, todayCount = 320, weekCount = 5_000, allTimeCount = 80_000, rank = 1),
            FriendGroupMemberRow("2", "فاطمة", todayCount = 210, weekCount = 3_200, allTimeCount = 55_000, rank = 2),
            FriendGroupMemberRow("aa", "أنت", todayCount = 180, weekCount = 2_900, allTimeCount = 40_000, rank = 3),
            FriendGroupMemberRow("4", "يوسف", todayCount = 120, weekCount = 1_300, allTimeCount = 70_000, rank = 4),
        ),
    )

    private val sampleDetailAsMember = sampleDetail.copy(isOwner = false)

    private val hubLeaderboard = GroupsLeaderboardSnapshot(
        roundId = "2026-12-12",
        updatedAtMillis = 1_732_000_000_000L,
        rankedGroupCount = 4,
        entries = listOf(
            GroupsLeaderboardEntry("g1", "أهل الصلاة", 5, 12_400, 1),
            GroupsLeaderboardEntry("g-mine", "مجموعة العائلة", 4, 9_800, 2),
            GroupsLeaderboardEntry("g3", "أصدقاء الذكر", 6, 7_200, 3),
            GroupsLeaderboardEntry("g4", "فريق الخير", 3, 4_100, 4),
        ),
    )

    private val sampleChampion = GroupWeeklyChampion(
        roundId = "2026-12-05",
        winnerGroupId = "g1",
        winnerName = "أهل الصلاة",
        total = 15_600,
        memberCount = 5,
    )

    @Composable
    private fun hubScaffold(state: GroupsListUiState) {
        Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
            GroupsListContent(
                state = state,
                onBack = {},
                onOpenGroup = {},
                onRefresh = {},
                onCreate = {},
                onJoin = {},
                onDismissDialogs = {},
                onDraftName = {},
                onDraftCode = {},
                onSubmitCreate = {},
                onSubmitJoin = {},
                onHubFilter = {},
            )
        }
    }

    @Test
    fun challengesHubGroupsChipScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MohamedLoversPalette.DeepBlue)
                        .padding(16.dp),
                ) {
                    ChallengesHubShortcutChips(
                        showHeroesChip = true,
                        onHeroesClick = {},
                        onMyGroups = {},
                        onAhlAdhikr = {},
                        onAhlAlfadl = {},
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "challenges_groups_chip")
    }

    @Test
    fun groupsListEmptyScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                hubScaffold(GroupsListUiState(loading = false))
            }
        }
        waitForIdle()
        capture(this.activity, "groups_list_empty")
    }

    @Test
    fun groupsCreateDialogScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsCreateDialogPreview()
            }
        }
        waitForIdle()
        capture(this.activity, "groups_create_dialog")
    }

    @Test
    fun groupsJoinDialogScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsJoinDialogPreview()
            }
        }
        waitForIdle()
        capture(this.activity, "groups_join_dialog")
    }

    @Test
    fun groupsHubAllMaskedScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                hubScaffold(
                    GroupsListUiState(
                        loading = false,
                        hubFilter = GroupsHubFilter.ALL,
                        myGroupIds = setOf("g-mine"),
                        weeklyChampion = sampleChampion,
                        leaderboard = hubLeaderboard,
                        roundScoreMaskActive = true,
                    ),
                )
            }
        }
        waitForIdle()
        capture(this.activity, "groups_hub_all_masked")
    }

    @Test
    fun groupsHubAllScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                hubScaffold(
                    GroupsListUiState(
                        loading = false,
                        hubFilter = GroupsHubFilter.ALL,
                        myGroupIds = setOf("g-mine"),
                        weeklyChampion = sampleChampion,
                        leaderboard = hubLeaderboard,
                    ),
                )
            }
        }
        waitForIdle()
        capture(this.activity, "groups_hub_all")
    }

    @Test
    fun groupsHubMineFilterScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                hubScaffold(
                    GroupsListUiState(
                        loading = false,
                        hubFilter = GroupsHubFilter.MINE,
                        myGroupIds = setOf("g-mine"),
                        weeklyChampion = sampleChampion,
                        leaderboard = hubLeaderboard,
                    ),
                )
            }
        }
        waitForIdle()
        capture(this.activity, "groups_hub_mine_filter")
    }

    @Test
    fun groupDetailZeroScoresScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val zeroMembers = listOf(
            FriendGroupMemberRow("aa", "أنت", isOwner = true, todayCount = 0, weekCount = 0, allTimeCount = 0, rank = 1),
            FriendGroupMemberRow("2", "فاطمة", todayCount = 0, weekCount = 0, allTimeCount = 0, rank = 2),
            FriendGroupMemberRow("4", "يوسف", todayCount = 0, weekCount = 0, allTimeCount = 0, rank = 3),
        )
        val zeroDetail = sampleDetail.copy(
            viewerUid = "aa",
            isOwner = true,
            totals = GroupTotals(today = 0, week = 0, allTime = 0),
            members = zeroMembers,
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = zeroDetail,
                            period = GroupLeaderboardPeriod.TODAY,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_zero_scores")
    }

    @Test
    fun groupDetailAfterInviteJoinScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val joinedMembers = listOf(
            FriendGroupMemberRow("1", "أحمد", isOwner = true, todayCount = 4, weekCount = 4, allTimeCount = 4, rank = 1),
            FriendGroupMemberRow("aa", "أنت", todayCount = 4, weekCount = 4, allTimeCount = 4, rank = 2),
            FriendGroupMemberRow("4", "يوسف", todayCount = 4, weekCount = 4, allTimeCount = 4, rank = 3),
        )
        val joinedTodayTotal = joinedMembers.sumOf { it.todayCount }
        val joined = sampleDetailAsMember.copy(
            name = "مجموعة الأصدقاء",
            viewerUid = "aa",
            memberCount = joinedMembers.size,
            totals = GroupTotals(
                today = joinedTodayTotal,
                week = joinedTodayTotal,
                allTime = joinedTodayTotal,
            ),
            members = joinedMembers,
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = joined,
                            period = GroupLeaderboardPeriod.TODAY,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_after_invite_join")
    }

    @Test
    fun groupDetailLeaderboardScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = sampleDetail.copy(
                                totals = GroupTotals(today = 830, week = 12_400, allTime = 245_000),
                            ),
                            period = GroupLeaderboardPeriod.WEEK,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_leaderboard")
    }

    @Test
    fun groupDetailJoinRequestPendingScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val otherGroup = sampleDetail.copy(
            id = "g-other",
            name = "صل على رسول الله",
            isOwner = false,
            viewerIsMember = false,
            inviteCode = "",
            inviteUrl = "",
            totals = GroupTotals(today = 120, week = 919, allTime = 8_000),
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = otherGroup,
                            period = GroupLeaderboardPeriod.WEEK,
                            joinRequests = GroupJoinRequestContext(
                                viewerState = GroupJoinRequestViewerState.Pending,
                            ),
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_join_request_pending")
    }

    @Test
    fun groupDetailJoinRequestsOwnerScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = sampleDetail,
                            period = GroupLeaderboardPeriod.WEEK,
                            joinRequests = GroupJoinRequestContext(
                                viewerState = GroupJoinRequestViewerState.Hidden,
                                pendingRequests = listOf(
                                    GroupJoinRequest(
                                        uid = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
                                        displayName = "خالد",
                                        countryCode = "EG",
                                        requestedAtMillis = 1_732_000_000_000L,
                                    ),
                                    GroupJoinRequest(
                                        uid = "cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc",
                                        displayName = "مريم",
                                        countryCode = "SA",
                                        requestedAtMillis = 1_732_000_100_000L,
                                    ),
                                ),
                            ),
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_join_requests_owner")
    }

    @Test
    fun groupDetailNonMemberWeekScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val otherGroup = sampleDetail.copy(
            id = "g-other",
            name = "صل على رسول الله",
            isOwner = false,
            viewerIsMember = false,
            inviteCode = "",
            inviteUrl = "",
            totals = GroupTotals(today = 120, week = 919, allTime = 8_000),
            weekRank = 2,
            weekRankAmong = 4,
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = otherGroup,
                            period = GroupLeaderboardPeriod.WEEK,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_non_member_week")
    }

    @Test
    fun groupDetailTodayMaskedOwnGroupScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = sampleDetail,
                            period = GroupLeaderboardPeriod.TODAY,
                            roundScoreMaskActive = true,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_today_masked_own")
    }

    @Test
    fun groupDetailWeekMaskedOwnGroupScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = sampleDetail,
                            period = GroupLeaderboardPeriod.WEEK,
                            roundScoreMaskActive = true,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_week_masked_own")
    }

    @Test
    fun groupDetailTodayMaskedNonMemberScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val otherGroup = sampleDetail.copy(
            id = "g-other",
            name = "صل على رسول الله",
            isOwner = false,
            viewerIsMember = false,
            inviteCode = "",
            inviteUrl = "",
            totals = GroupTotals(today = 120, week = 919, allTime = 8_000),
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = otherGroup,
                            period = GroupLeaderboardPeriod.TODAY,
                            roundScoreMaskActive = true,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_today_masked_non_member")
    }

    @Test
    fun groupDetailWeekMaskedNonMemberScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val otherGroup = sampleDetail.copy(
            id = "g-other",
            name = "صل على رسول الله",
            isOwner = false,
            viewerIsMember = false,
            inviteCode = "",
            inviteUrl = "",
            totals = GroupTotals(today = 120, week = 919, allTime = 8_000),
            weekRank = 2,
            weekRankAmong = 4,
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = otherGroup,
                            period = GroupLeaderboardPeriod.WEEK,
                            roundScoreMaskActive = true,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_week_masked_non_member")
    }

    @Test
    fun groupDetailOwnGroupWeekMatchesHubScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val ownWeek = 4_845
        val own = sampleDetail.copy(
            id = "g-mine",
            name = "المحبون",
            totals = GroupTotals(today = 335, week = ownWeek, allTime = 50_000),
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = own,
                            period = GroupLeaderboardPeriod.WEEK,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_own_week")
    }

    @Test
    fun groupDetailMemberScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = sampleDetailAsMember,
                            period = GroupLeaderboardPeriod.TODAY,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_member")
    }

    @Test
    fun groupsRankingScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupsRankingPreviewBody(
                        state = GroupsRankingUiState(
                            loading = false,
                            myGroupIds = setOf("g-mine"),
                            weeklyChampion = GroupWeeklyChampion(
                                roundId = "2026-12-05",
                                winnerGroupId = "g1",
                                winnerName = "أهل الصلاة",
                                total = 15_600,
                                memberCount = 5,
                            ),
                            snapshot = GroupsLeaderboardSnapshot(
                                roundId = "2026-12-12",
                                updatedAtMillis = 1_732_000_000_000L,
                                rankedGroupCount = 4,
                                entries = listOf(
                                    GroupsLeaderboardEntry("g1", "أهل الصلاة", 5, 12_400, 1),
                                    GroupsLeaderboardEntry("g-mine", "مجموعة العائلة", 4, 9_800, 2),
                                    GroupsLeaderboardEntry("g3", "أصدقاء الذكر", 6, 7_200, 3),
                                    GroupsLeaderboardEntry("g4", "فريق الخير", 3, 4_100, 4),
                                ),
                            ),
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "groups_ranking")
    }

    @Test
    fun groupDetailRankScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(GroupsNavyForTest)) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = sampleDetail,
                            period = GroupLeaderboardPeriod.WEEK,
                        ),
                    )
                }
            }
        }
        waitForIdle()
        capture(this.activity, "group_detail_rank")
    }

    private val GroupsNavyForTest = androidx.compose.ui.graphics.Color(0xFF09142B)

    private fun capture(activity: ComponentActivity?, name: String) {
        val act = activity ?: return
        val view = act.window.decorView
        if (view.width <= 0 || view.height <= 0) return
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = File(repoRoot(), "build/screenshots/groups/$name.png")
        out.parentFile?.mkdirs()
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!)
        if (!File(dir, "app").isDirectory) dir = dir.parentFile!!
        return dir
    }
}
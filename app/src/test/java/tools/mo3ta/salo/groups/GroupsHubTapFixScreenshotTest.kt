package tools.mo3ta.salo.groups

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.groups.FriendGroups
import tools.mo3ta.salo.data.groups.FriendGroupsSessionCache
import tools.mo3ta.salo.data.groups.SessionCachedFriendGroups
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupMemberRow
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardEntry
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import tools.mo3ta.salo.presentation.GroupsHubFilter
import tools.mo3ta.salo.presentation.GroupsListUiState
import tools.mo3ta.salo.ui.groups.GroupDetailScreen
import tools.mo3ta.salo.ui.groups.GroupsListContent
import tools.mo3ta.salo.ui.groups.GroupsListScreen

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class GroupsHubTapFixScreenshotTest {

    private val hubLeaderboard = GroupsLeaderboardSnapshot(
        entries = listOf(
            GroupsLeaderboardEntry("g-mine", "المحبون", 4, 4_845, 1),
            GroupsLeaderboardEntry("g-target", "صل على رسول الله", 3, 9_800, 2),
        ),
    )

    private val detailById = mapOf(
        "g-target" to FriendGroupDetail(
            id = "g-target",
            name = "صل على رسول الله",
            inviteCode = "",
            memberCount = 3,
            isOwner = false,
            viewerIsMember = false,
            totals = GroupTotals(today = 120, week = 9_800, allTime = 12_000),
            viewerUid = "viewer",
            period = GroupLeaderboardPeriod.WEEK.wire,
            inviteUrl = "",
            members = listOf(
                FriendGroupMemberRow("1", "أحمد", todayCount = 40, weekCount = 5_000, allTimeCount = 5_000, rank = 1),
            ),
        ),
    )

    private val fakeDelegate = object : FriendGroups {
        override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> =
            Result.success(listOf(FriendGroupSummary(id = "g-mine", name = "المحبون", memberCount = 4)))

        override suspend fun loadGroupsLeaderboard(): Result<GroupsLeaderboardSnapshot> =
            Result.success(hubLeaderboard)

        override suspend fun loadWeeklyGroupChampion(): Result<GroupWeeklyChampion?> = Result.success(null)

        override suspend fun loadGroup(
            groupId: String,
            period: GroupLeaderboardPeriod,
            weekRankAmong: Int?,
        ): Result<FriendGroupDetail> {
            val detail = detailById[groupId] ?: detailById["g-target"]!!
            return Result.success(detail.copy(period = period.wire))
        }

        override suspend fun create(name: String): Result<FriendGroupSummary> =
            Result.failure(UnsupportedOperationException())

        override suspend fun join(code: String): Result<FriendGroupSummary> =
            Result.failure(UnsupportedOperationException())

        override suspend fun rename(groupId: String, name: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun leave(groupId: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun removeMember(groupId: String, targetUid: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun deleteGroup(groupId: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun loadMyPendingJoinRequestGroupId(): Result<String?> =
            Result.success(null)

        override suspend fun loadJoinRequestContext(groupId: String) =
            Result.success(tools.mo3ta.salo.domain.GroupJoinRequestContext())

        override suspend fun submitJoinRequest(groupId: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun cancelJoinRequest(groupId: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun acceptJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun rejectJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())
    }

    @Before
    fun warmSessionCache() {
        loadKoinModules(
            module {
                single<FriendGroups> {
                    SessionCachedFriendGroups(fakeDelegate, FriendGroupsSessionCache())
                }
            },
        )
        runBlocking {
            val groups = GlobalContext.get().get<FriendGroups>()
            groups.loadMyGroups()
            groups.loadGroupsLeaderboard()
            groups.loadGroup("g-target", GroupLeaderboardPeriod.WEEK)
        }
    }

    @Test
    fun captureHubAllTab() = runAndroidComposeUiTest<ComponentActivity> {
        val outDir = screenshotOutputDir()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).height(900.dp)) {
                    GroupsListContent(
                        state = GroupsListUiState(
                            loading = false,
                            hubFilter = GroupsHubFilter.ALL,
                            myGroupIds = setOf("g-mine"),
                            leaderboard = hubLeaderboard,
                            roundScoreMaskActive = false,
                        ),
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
        }
        waitForIdle()
        saveScreenshot(activity, outDir, "groups-hub-all-tab.png")
    }

    @Test
    fun captureOtherGroupDetail() = runAndroidComposeUiTest<ComponentActivity> {
        val outDir = screenshotOutputDir()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).height(900.dp).fillMaxSize()) {
                    var openGroupId by remember { mutableStateOf<String?>(null) }
                    if (openGroupId == null) {
                        GroupsListScreen(
                            onBack = {},
                            onOpenGroup = { openGroupId = it },
                        )
                    } else {
                        GroupDetailScreen(
                            groupId = openGroupId!!,
                            onBack = { openGroupId = null },
                            onDeleted = { openGroupId = null },
                        )
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithTag("groups_hub_row_g-target").performClick()
        waitForIdle()
        saveScreenshot(activity, outDir, "groups-detail-other-group.png")
    }
}

private fun screenshotOutputDir(): File {
    val pr = System.getenv("GROUPS_SCREENSHOT_PR")?.trim().orEmpty()
    val repoRoot = File(System.getProperty("user.dir")).let { if (it.name == "app") it.parentFile!! else it }
    val relative = if (pr.isNotEmpty()) "docs/screenshots/pr-$pr" else "docs/screenshots/groups-tap-fix"
    return File(repoRoot, relative).also { it.mkdirs() }
}

private fun saveScreenshot(activity: ComponentActivity?, dir: File, filename: String) {
    val view = activity!!.window.decorView
    val bitmap = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
    view.draw(Canvas(bitmap))
    File(dir, filename).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
}
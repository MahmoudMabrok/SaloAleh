package tools.mo3ta.salo.ui.groups

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupMemberRow
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.presentation.GroupDetailUiState
import tools.mo3ta.salo.presentation.GroupsListUiState
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GroupsScreenshotTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val sampleGroups = listOf(
        FriendGroupSummary(
            id = "g1",
            name = "أهل الصلاة",
            inviteCode = "ABCDEFGH",
            memberCount = 4,
            isOwner = true,
            totals = GroupTotals(today = 320, week = 4_200, allTime = 98_000),
        ),
        FriendGroupSummary(
            id = "g2",
            name = "مجموعة العائلة",
            inviteCode = "WXYZ2345",
            memberCount = 6,
            isOwner = false,
            totals = GroupTotals(today = 510, week = 6_100, allTime = 120_000),
        ),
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
        inviteUrl = "https://saloaleh.mahmoudmabrok.deno.net/groups/join?code=ABCDEFGH",
        members = listOf(
            FriendGroupMemberRow("1", "أحمد", isOwner = true, todayCount = 320, weekCount = 5_000, allTimeCount = 80_000, rank = 1),
            FriendGroupMemberRow("2", "فاطمة", todayCount = 210, weekCount = 3_200, allTimeCount = 55_000, rank = 2),
            FriendGroupMemberRow("aa", "أنت", todayCount = 180, weekCount = 2_900, allTimeCount = 40_000, rank = 3),
            FriendGroupMemberRow("4", "يوسف", todayCount = 120, weekCount = 1_300, allTimeCount = 70_000, rank = 4),
        ),
    )

    @Test
    fun groupsListEmptyScreenshot() {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsListContent(
                    state = GroupsListUiState(loading = false, groups = emptyList()),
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
                )
            }
        }
        composeRule.waitForIdle()
        capture("groups_list_empty")
    }

    @Test
    fun groupsListWithDataScreenshot() {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsListContent(
                    state = GroupsListUiState(loading = false, groups = sampleGroups),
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
                )
            }
        }
        composeRule.waitForIdle()
        capture("groups_list")
    }

    @Test
    fun groupsCreateDialogScreenshot() {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsListContent(
                    state = GroupsListUiState(
                        loading = false,
                        groups = emptyList(),
                        showCreateDialog = true,
                        draftName = "أهل الذكر",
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
                )
            }
        }
        composeRule.waitForIdle()
        capture("groups_create_dialog")
    }

    @Test
    fun groupDetailLeaderboardScreenshot() {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier.fillMaxSize().background(MohamedLoversPalette.DeepBlue),
                ) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = sampleDetail,
                            period = GroupLeaderboardPeriod.TODAY,
                        ),
                    )
                }
            }
        }
        composeRule.waitForIdle()
        capture("group_detail_leaderboard")
    }

    private fun capture(name: String) {
        val view = composeRule.activity.window.decorView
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
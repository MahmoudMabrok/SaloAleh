package tools.mo3ta.salo.groups

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.groups.FriendGroups
import tools.mo3ta.salo.data.referral.ReferralStore
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupInviteLink
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.MohamedLoversCompetitionWindow
import tools.mo3ta.salo.domain.RoundScoreMaskGate
import tools.mo3ta.salo.data.time.NetworkTimeProvider
import kotlinx.datetime.Instant
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import tools.mo3ta.salo.presentation.GroupsListViewModel
import tools.mo3ta.salo.ui.groups.GroupsListScreen
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class)
@OptIn(ExperimentalTestApi::class)
class GroupInviteLaunchRobolectricTest {

    @Before
    fun setMain() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun resetMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun intentData_customScheme_parsesInviteCode() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("saloaleh://group?code=ABCDEFGH"))
        val code = GroupInviteLink.parseInviteCode(intent.data.toString())
        assertEquals("ABCDEFGH", code)
    }

    @Test
    fun intentData_webGroupUrl_parsesInviteCode() {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://kamapp-3b3ac.web.app/group?code=ABCDEFGH"),
        )
        val code = GroupInviteLink.parseInviteCode(intent.data.toString())
        assertEquals("ABCDEFGH", code)
    }

    @Test
    fun pendingInviteCode_triggersJoinAndOpenDetail() = runAndroidComposeUiTest<ComponentActivity> {
        val fake = TrackingFriendGroups()
        val viewModel = GroupsListViewModel(fake, inactiveRoundScoreMaskGate())
        var openedGroupId: String? = null
        var handled = false

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsListScreen(
                    onBack = {},
                    onOpenGroup = { openedGroupId = it },
                    pendingInviteCode = "ABCDEFGH",
                    onPendingInviteHandled = { handled = true },
                    viewModel = viewModel,
                )
            }
        }
        waitForIdle()

        assertTrue(handled)
        assertEquals("ABCDEFGH", fake.lastJoinCode)
        assertEquals("joined-via-invite", openedGroupId)
    }

    @Test
    fun installReferrerPending_roundTripsReferralStore() {
        val store = ReferralStore(MapSettings())
        store.savePendingGroupInviteCode("ABCDEFGH")
        assertEquals("ABCDEFGH", store.getPendingGroupInviteCode())
        store.clearPendingGroupInviteCode()
        assertEquals(null, store.getPendingGroupInviteCode())
    }

    private fun inactiveRoundScoreMaskGate(): RoundScoreMaskGate {
        val time = object : NetworkTimeProvider {
            override fun prime() {}
            override fun getCompetitionWindow() = MohamedLoversCompetitionWindow(
                networkNow = Instant.parse("2026-11-05T20:00:00Z"),
                roundEnd = Instant.parse("2026-11-06T15:00:00Z"),
                roundKey = "2026-11-06",
            )
        }
        return RoundScoreMaskGate(time)
    }

    private class TrackingFriendGroups : FriendGroups {
        var lastJoinCode: String? = null

        override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> =
            Result.success(emptyList())

        override suspend fun create(name: String): Result<FriendGroupSummary> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun join(code: String): Result<FriendGroupSummary> {
            lastJoinCode = code
            return Result.success(
                FriendGroupSummary(id = "joined-via-invite", name = "Joined", totals = GroupTotals()),
            )
        }

        override suspend fun loadGroup(
            groupId: String,
            period: GroupLeaderboardPeriod,
            weekRankAmong: Int?,
        ): Result<FriendGroupDetail> = Result.failure(IllegalStateException("unused"))

        override suspend fun rename(groupId: String, name: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun leave(groupId: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun removeMember(groupId: String, targetUid: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun deleteGroup(groupId: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun loadMyPendingJoinRequestGroupId(): Result<String?> =
            Result.success(null)

        override suspend fun loadJoinRequestContext(groupId: String) =
            Result.success(tools.mo3ta.salo.domain.GroupJoinRequestContext())

        override suspend fun submitJoinRequest(groupId: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun cancelJoinRequest(groupId: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun acceptJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun rejectJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun loadGroupsLeaderboard(): Result<GroupsLeaderboardSnapshot> =
            Result.success(GroupsLeaderboardSnapshot())

        override suspend fun loadWeeklyGroupChampion(): Result<GroupWeeklyChampion?> =
            Result.success(null)
    }
}
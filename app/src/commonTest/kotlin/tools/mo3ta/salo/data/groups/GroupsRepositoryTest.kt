package tools.mo3ta.salo.data.groups

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.community.ExperiencesApiOrigin
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupMemberRow
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.GroupsException
import tools.mo3ta.salo.domain.GroupsFailure
import tools.mo3ta.salo.domain.validateGroupNameInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GroupsRepositoryTest {

    private class FakeOrigin : ExperiencesApiOrigin {
        var url: String = "https://api.test"
        override suspend fun current(): String = url
    }

    private class FakeRemote : GroupsRemote {
        var lastStats: GroupsStatsPayload? = null
        val groups = mutableListOf<FriendGroupSummary>()

        override suspend fun listGroups(baseUrl: String, uid: String): List<FriendGroupSummary> = groups

        override suspend fun createGroup(
            baseUrl: String,
            uid: String,
            displayName: String,
            name: String,
        ): FriendGroupSummary {
            val g = FriendGroupSummary(id = "g1", name = name, inviteCode = "ABCDEFGH", isOwner = true)
            groups.add(g)
            return g
        }

        override suspend fun joinGroup(
            baseUrl: String,
            uid: String,
            displayName: String,
            code: String,
        ): FriendGroupSummary = groups.first()

        override suspend fun fetchGroup(
            baseUrl: String,
            uid: String,
            groupId: String,
            period: GroupLeaderboardPeriod,
        ): FriendGroupDetail = FriendGroupDetail(
            id = groupId,
            name = "فريق",
            members = listOf(
                FriendGroupMemberRow(uid = uid, displayName = "أنا", rank = 1, todayCount = 10),
            ),
            viewerUid = uid,
            period = period.wire,
        )

        override suspend fun renameGroup(baseUrl: String, uid: String, groupId: String, name: String) {}
        override suspend fun leaveGroup(baseUrl: String, uid: String, groupId: String) {}
        override suspend fun removeMember(baseUrl: String, uid: String, groupId: String, targetUid: String) {}
        override suspend fun deleteGroup(baseUrl: String, uid: String, groupId: String) {}

        override suspend fun publishStats(baseUrl: String, payload: GroupsStatsPayload) {
            lastStats = payload
        }
    }

    @Test
    fun validateGroupNameInput_rejects_links() {
        assertTrue(validateGroupNameInput("أهل الصلاة"))
        assertFalse(validateGroupNameInput("https://spam.com"))
    }

    @Test
    fun create_rejects_blank_name() = runTest {
        val repo = GroupsRepository(FakeRemote(), FakeOrigin(), session())
        val result = repo.create("   ")
        assertTrue(result.isFailure)
        assertEquals(GroupsFailure.Rejected, (result.exceptionOrNull() as GroupsException).failure)
    }

    @Test
    fun flushStatsSync_sends_queued_payload() = runTest {
        val remote = FakeRemote()
        val repo = GroupsRepository(remote, FakeOrigin(), session())
        repo.queueStatsSync(
            today = LocalDate(2026, 12, 9),
            todayCount = 40,
            weekCount = 200,
            allTimeCount = 5000,
            roundKey = "2026-12-12",
        )
        repo.flushStatsSync()
        assertEquals(40, remote.lastStats?.todayCount)
        assertEquals(session().getOrCreateUid(), remote.lastStats?.uid)
    }

    private fun session(): MohamedLoversSessionStore {
        val store = MohamedLoversSessionStore(MapSettings())
        store.adoptRestoredUid("11111111-1111-1111-1111-111111111111")
        return store
    }
}
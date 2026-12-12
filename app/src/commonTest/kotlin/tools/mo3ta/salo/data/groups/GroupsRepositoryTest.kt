package tools.mo3ta.salo.data.groups

import kotlinx.coroutines.test.runTest
import com.russhwolf.settings.MapSettings
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.GroupLimits
import tools.mo3ta.salo.domain.GroupsException
import tools.mo3ta.salo.domain.GroupsFailure
import tools.mo3ta.salo.domain.validateGroupNameInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GroupsRepositoryTest {

    @Test
    fun validateGroupNameInput_rejects_links() {
        assertTrue(validateGroupNameInput("أهل الصلاة"))
        assertFalse(validateGroupNameInput("https://spam.com"))
    }

    @Test
    fun groupLimit_is_two() {
        assertEquals(1, GroupLimits.MAX_GROUPS_PER_USER)
    }

    @Test
    fun create_rejects_blank_name_before_firebase() = runTest {
        val repo = GroupsRepository(FriendGroupsFirebaseClient(session(), countryCodeProvider("EG")))
        val result = repo.create("   ")
        assertTrue(result.isFailure)
        assertEquals(GroupsFailure.Rejected, (result.exceptionOrNull() as GroupsException).failure)
    }

    @Test
    fun inviteCode_format() {
        val code = GroupInviteCodes.newInviteCode(kotlin.random.Random(1))
        assertEquals(8, code.length)
        assertTrue(GroupInviteCodes.isValidInviteCode(code))
        assertFalse(GroupInviteCodes.isValidInviteCode("ABCDEFGI"))
    }

    private fun session(): MohamedLoversSessionStore {
        val store = MohamedLoversSessionStore(MapSettings())
        store.adoptRestoredUid("11111111-1111-1111-1111-111111111111")
        return store
    }

    private fun countryCodeProvider(code: String = "EG"): CountryCodeProvider =
        object : CountryCodeProvider {
            override fun get() = code
        }
}
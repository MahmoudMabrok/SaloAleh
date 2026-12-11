package tools.mo3ta.salo.groups

import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.parametersOf
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.groups.FriendGroups
import tools.mo3ta.salo.data.groups.GroupsRepository
import tools.mo3ta.salo.data.groups.SessionCachedFriendGroups
import tools.mo3ta.salo.presentation.GroupDetailViewModel
import tools.mo3ta.salo.presentation.GroupsListViewModel
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class)
class FriendGroupsKoinModuleRobolectricTest {

    @Test
    fun friendGroupsGraphResolvesWithoutRecursiveBinding() {
        val koin = GlobalContext.get()

        val groups = koin.get<FriendGroups>()
        assertTrue(groups is SessionCachedFriendGroups)
        val delegateField = SessionCachedFriendGroups::class.java.getDeclaredField("delegate")
        delegateField.isAccessible = true
        assertTrue(delegateField.get(groups) is GroupsRepository)

        koin.get<GroupsListViewModel>()
        koin.get<GroupDetailViewModel> { parametersOf("test-group-id") }
    }
}
package tools.mo3ta.salo.presentation

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import tools.mo3ta.salo.analytics.AnalyticsManager
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeFirebaseClient
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.data.firebase.FirestoreMirror
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import tools.mo3ta.salo.data.quran.QuranChallengeFirebaseClient
import tools.mo3ta.salo.data.quran.QuranChallengeStore
import tools.mo3ta.salo.data.quran.QuranMushafMilestoneStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.ALBAQARA_MUSHAF_END_PAGE
import tools.mo3ta.salo.domain.MushafPageCreditFeedback

class AlBaqaraChallengeViewModelCompletionTest {

    private fun viewModel(): AlBaqaraChallengeViewModel {
        val analytics = object : AnalyticsManager {
            override fun setUserId(uid: String) {}
            override fun logAction(name: String, params: Map<String, String>) {}
            override fun logView(name: String, params: Map<String, String>) {}
            override fun logCrash(params: Map<String, String>) {}
        }
        val mirror = FirestoreMirror()
        return AlBaqaraChallengeViewModel(
            store = AlBaqaraChallengeStore(MapSettings()),
            firebaseClient = AlBaqaraChallengeFirebaseClient(mirror, analytics),
            sessionStore = MohamedLoversSessionStore(MapSettings()),
            countryCodeProvider = object : CountryCodeProvider {
                override fun get() = "EG"
            },
            quranStore = QuranChallengeStore(MapSettings()),
            quranFirebaseClient = QuranChallengeFirebaseClient(mirror, analytics),
            challengeBadgeStore = ChallengeBadgeStore(MapSettings()),
            khatmaStore = KhatmaStore(MapSettings()),
            quranReadActivityStore = QuranReadActivityStore(MapSettings()),
            mushafMilestoneStore = QuranMushafMilestoneStore(MapSettings()),
            dailyGoalHaptic = tools.mo3ta.salo.data.engagement.DailyGoalHapticFeedback(
                tools.mo3ta.salo.data.notification.NotificationSettingsStore(MapSettings()),
                tools.mo3ta.salo.data.engagement.DailyGoalStore(MapSettings()),
            ),
        )
    }

    @Test
    fun autoComplete_incrementsOncePerMushafSession() {
        val vm = viewModel()
        vm.onMushafReaderOpened()
        vm.onMushafPageQualified(ALBAQARA_MUSHAF_END_PAGE)
        assertEquals(1, vm.state.value.todayCount)
        assertTrue(vm.state.value.showCompletionCelebration)
        assertTrue(vm.state.value.dismissMushafReader)

        vm.onMushafPageQualified(ALBAQARA_MUSHAF_END_PAGE)
        assertEquals(1, vm.state.value.todayCount)
    }

    @Test
    fun manualBeforeMushaf_skipsAutoCompleteOnEndPage() {
        val vm = viewModel()
        vm.onReadTap()
        assertEquals(1, vm.state.value.todayCount)
        vm.onMushafReaderOpened()
        vm.onMushafPageQualified(ALBAQARA_MUSHAF_END_PAGE)
        assertEquals(1, vm.state.value.todayCount)
        assertFalse(vm.state.value.showCompletionCelebration)
    }

    @Test
    fun alreadyCountedEndPage_stillCelebratesWhenBaqaraSessionReachesIt() {
        val vm = viewModel()
        // Page 49 was already credited to the Quran challenge earlier today
        // (e.g. via the Quran challenge's own Mushaf entry, no Baqara session).
        assertTrue(vm.onMushafPageQualified(ALBAQARA_MUSHAF_END_PAGE) is MushafPageCreditFeedback)
        assertEquals(1, vm.state.value.quranTodayCount)
        assertEquals(0, vm.state.value.todayCount)
        assertFalse(vm.state.value.showCompletionCelebration)

        // A Baqara Mushaf session that dwells on the end page again must still
        // record the reading and celebrate — without double-counting the page.
        vm.onMushafReaderOpened()
        assertTrue(vm.onMushafPageQualified(ALBAQARA_MUSHAF_END_PAGE) == null)
        assertEquals(1, vm.state.value.quranTodayCount)
        assertEquals(1, vm.state.value.todayCount)
        assertTrue(vm.state.value.showCompletionCelebration)
        assertTrue(vm.state.value.dismissMushafReader)
    }

    @Test
    fun secondCompletionSameDay_celebratesAgain() {
        val vm = viewModel()
        vm.onMushafReaderOpened()
        vm.onMushafPageQualified(ALBAQARA_MUSHAF_END_PAGE)
        assertEquals(1, vm.state.value.todayCount)
        assertTrue(vm.state.value.showCompletionCelebration)

        // Completion auto-closed the reader; dismissing the celebration and
        // reading Baqara again in a new session the same day must celebrate again.
        vm.onMushafDismissConsumed()
        vm.onCompletionCelebrationDismissed()
        assertFalse(vm.state.value.showCompletionCelebration)

        vm.onMushafReaderOpened()
        vm.onMushafPageQualified(ALBAQARA_MUSHAF_END_PAGE)
        assertEquals(2, vm.state.value.todayCount)
        assertEquals(1, vm.state.value.quranTodayCount)
        assertTrue(vm.state.value.showCompletionCelebration)
        assertTrue(vm.state.value.dismissMushafReader)
    }

    @Test
    fun manualAfterAutoComplete_sameSession_doesNotDoubleCount() {
        val vm = viewModel()
        vm.onMushafReaderOpened()
        vm.onMushafPageQualified(ALBAQARA_MUSHAF_END_PAGE)
        assertEquals(1, vm.state.value.todayCount)
        vm.onReadTap()
        assertEquals(1, vm.state.value.todayCount)
        assertTrue(vm.state.value.showQuranCreditDialog)
    }
}
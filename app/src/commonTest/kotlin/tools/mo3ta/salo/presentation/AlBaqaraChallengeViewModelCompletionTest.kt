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
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.ALBAQARA_MUSHAF_END_PAGE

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
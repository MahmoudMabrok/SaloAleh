package tools.mo3ta.salo.presentation

import com.russhwolf.settings.MapSettings
import tools.mo3ta.salo.analytics.NoOpAnalyticsManager
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.data.engagement.DailyGoalHapticFeedback
import tools.mo3ta.salo.data.engagement.DailyGoalStore
import tools.mo3ta.salo.data.notification.NotificationSettingsStore
import tools.mo3ta.salo.data.firebase.FirestoreMirror
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.MushafLastPageReader
import tools.mo3ta.salo.data.quran.QuranChallengeFirebaseClient
import tools.mo3ta.salo.data.quran.QuranChallengeStore
import tools.mo3ta.salo.data.quran.QuranMushafMilestoneStore
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import tools.mo3ta.salo.data.rajab.RajabCompletionsFirebaseClient
import tools.mo3ta.salo.data.rajab.RajabKhatmaReportStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Opening the Quran challenge builds this ViewModel immediately. Construction
 * used to call today() from init before the Cairo zone property existed, which
 * threw and killed the screen.
 */
class QuranChallengeViewModelKhatmaTest {

    @Test
    fun constructionLoadsKhatmaOneForCairoToday() {
        val settings = MapSettings()
        val viewModel = QuranChallengeViewModel(
            store = QuranChallengeStore(settings),
            firebaseClient = QuranChallengeFirebaseClient(FirestoreMirror(), NoOpAnalyticsManager()),
            sessionStore = MohamedLoversSessionStore(settings),
            countryCodeProvider = object : CountryCodeProvider {
                override fun get(): String = "EG"
            },
            challengeBadgeStore = ChallengeBadgeStore(settings),
            khatmaStore = KhatmaStore(settings),
            mushafLastPage = MushafLastPageReader { null },
            quranReadActivityStore = QuranReadActivityStore(settings),
            mushafMilestoneStore = QuranMushafMilestoneStore(settings),
            rajabKhatmaReportStore = RajabKhatmaReportStore(settings),
            rajabCompletionsClient = RajabCompletionsFirebaseClient(
                MohamedLoversSessionStore(settings),
                object : CountryCodeProvider {
                    override fun get(): String = "EG"
                },
            ),
            dailyGoalHaptic = DailyGoalHapticFeedback(
                NotificationSettingsStore(settings),
                DailyGoalStore(settings),
            ),
        )

        val khatma = viewModel.state.value.khatma
        assertEquals(1, khatma.number)
        assertEquals(0, khatma.readCount)
        assertNotNull(khatma.start)
        assertNull(viewModel.state.value.khatmaSeedPage)
    }
}

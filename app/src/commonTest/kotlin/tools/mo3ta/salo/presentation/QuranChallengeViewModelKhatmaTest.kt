package tools.mo3ta.salo.presentation

import com.russhwolf.settings.MapSettings
import tools.mo3ta.salo.analytics.NoOpAnalyticsManager
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.data.firebase.FirestoreMirror
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.MushafLastPageReader
import tools.mo3ta.salo.data.quran.QuranChallengeFirebaseClient
import tools.mo3ta.salo.data.quran.QuranChallengeStore
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import tools.mo3ta.salo.data.community.ExperiencesApiOrigin
import tools.mo3ta.salo.data.rajab.RajabKhatmaCompletionRemote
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
            rajabKhatmaReportStore = RajabKhatmaReportStore(settings),
            rajabKhatmaCompletionRemote = object : RajabKhatmaCompletionRemote {
                override suspend fun reportCompletion(baseUrl: String, payload: tools.mo3ta.salo.data.rajab.RajabKhatmaCompletionPayload) = false
            },
            experiencesApiOrigin = object : ExperiencesApiOrigin {
                override suspend fun current() = ""
            },
        )

        val khatma = viewModel.state.value.khatma
        assertEquals(1, khatma.number)
        assertEquals(0, khatma.readCount)
        assertNotNull(khatma.start)
        assertNull(viewModel.state.value.khatmaSeedPage)
    }
}

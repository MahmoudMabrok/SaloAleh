package tools.mo3ta.salo.ui.albaqara

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import com.russhwolf.settings.MapSettings
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.analytics.AnalyticsManager
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeFirebaseClient
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.data.firebase.FirestoreMirror
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.QuranChallengeFirebaseClient
import tools.mo3ta.salo.data.quran.QuranChallengeStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.ALBAQARA_MUSHAF_START_PAGE
import tools.mo3ta.salo.presentation.AlBaqaraChallengeViewModel
import tools.mo3ta.salo.ui.AlBaqaraChallengeScreen
import tools.mo3ta.salo.ui.quran.QuranMushafReader

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class AlBaqaraMushafScreenshotTest {

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun outDir(): File = File(repoRoot(), "docs/screenshots/baqara-mushaf").apply { mkdirs() }

    private fun capture(activity: ComponentActivity?, name: String) {
        runCatching {
            val view = activity!!.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            File(outDir(), "$name.png").outputStream().use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    private fun analytics(): AnalyticsManager = object : AnalyticsManager {
        override fun setUserId(uid: String) {}
        override fun logAction(name: String, params: Map<String, String>) {}
        override fun logView(name: String, params: Map<String, String>) {}
    }

    private fun viewModel(): AlBaqaraChallengeViewModel {
        val mirror = FirestoreMirror()
        val analytics = analytics()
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
        )
    }

    @Test
    fun challengeScreen_showsMushafAction() = runAndroidComposeUiTest<ComponentActivity> {
        val vm = viewModel()
        vm.onScreenEntered()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlBaqaraChallengeScreen(onBack = {}, viewModel = vm)
            }
        }
        waitForIdle()
        onNodeWithText("اقرأ البقرة في المصحف").assertIsDisplayed()
        capture(activity, "challenge-screen-mushaf-action")
    }

    @Test
    fun mushafReader_opensOnBaqaraFirstPage() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranMushafReader(
                    initialPage = ALBAQARA_MUSHAF_START_PAGE,
                    alreadyCounted = emptySet(),
                    onPageQualified = {},
                    onClose = {},
                    modifier = Modifier.fillMaxSize(),
                    persistLastPage = false,
                )
            }
        }
        waitForIdle()
        onNodeWithText("البقرة", substring = true).assertIsDisplayed()
        capture(activity, "mushaf-reader-page-2")
    }
}
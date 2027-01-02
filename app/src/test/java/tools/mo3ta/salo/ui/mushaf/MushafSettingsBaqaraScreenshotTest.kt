package tools.mo3ta.salo.ui.mushaf

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.Alignment
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.russhwolf.settings.MapSettings
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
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
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.data.quran.QuranChallengeFirebaseClient
import tools.mo3ta.salo.data.quran.QuranChallengeStore
import tools.mo3ta.salo.data.quran.QuranMushafMilestoneStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.ALBAQARA_MUSHAF_START_PAGE
import tools.mo3ta.salo.presentation.AlBaqaraChallengeViewModel
import tools.mo3ta.salo.ui.albaqara.AlBaqaraCompletionCelebration
import tools.mo3ta.salo.ui.quran.MushafReaderBody
import tools.mo3ta.salo.ui.quran.MushafReaderSettingsPanel

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class MushafSettingsBaqaraScreenshotTest {

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun outDir(): File =
        File(repoRoot(), "docs/screenshots/mushaf-settings-baqara").apply { mkdirs() }

    private fun AndroidComposeUiTest<ComponentActivity>.captureDecor(name: String) {
        val file = File(outDir(), "$name.png")
        val bitmap = renderDecorBitmap()
        bitmap.assertNotMostlyBlank()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun AndroidComposeUiTest<ComponentActivity>.renderDecorBitmap(): Bitmap {
        val view = activity!!.window.decorView
        val full = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(full))
        val cropHeight = minOf(full.height, (780 * view.resources.displayMetrics.density).toInt())
        return Bitmap.createBitmap(full, 0, 0, full.width, cropHeight)
    }

    private fun Bitmap.assertNotMostlyBlank() {
        val sample = IntArray(width * height)
        getPixels(sample, 0, width, 0, 0, width, height)
        val distinct = sample.map { it and 0x00FFFFFF }.toSet().size
        check(distinct > 20) { "capture looks blank ($distinct colors)" }
    }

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
    fun readerDoesNotShowInReaderSettingsButton() = runAndroidComposeUiTest<ComponentActivity> {
        runBlocking(Dispatchers.Default) { GlobalContext.get().get<MushafReaderPreferences>().pageCurl = false }
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier.width(411.dp).height(780.dp).background(Color.White),
                ) {
                    MushafReaderBody(
                        startPage = ALBAQARA_MUSHAF_START_PAGE,
                        showSettingsChrome = false,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        waitForIdle()
        for (attempt in 0 until 40) {
            mainClock.advanceTimeBy(500)
            waitForIdle()
            try {
                renderDecorBitmap().assertNotMostlyBlank()
                break
            } catch (_: IllegalStateException) {
                if (attempt == 39) throw AssertionError("mushaf did not paint")
            }
        }
        assert(onAllNodesWithContentDescription("إعدادات المصحف").fetchSemanticsNodes().isEmpty())
        captureDecor("reader-no-settings-button")
    }

    @Test
    fun readerSettingsSheet_overReader() = runAndroidComposeUiTest<ComponentActivity> {
        GlobalContext.get().get<MushafReaderPreferences>().pageCurl = false
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier.width(411.dp).height(780.dp).background(Color.White),
                ) {
                    MushafReaderBody(
                        startPage = ALBAQARA_MUSHAF_START_PAGE,
                        showSettingsChrome = false,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                    )
                    MushafReaderSettingsPanel(
                        paperIsDark = false,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(400.dp),
                    )
                }
            }
        }
        waitForIdle()
        for (attempt in 0 until 40) {
            mainClock.advanceTimeBy(400)
            waitForIdle()
            try {
                onNodeWithText("المصحف", useUnmergedTree = true).assertIsDisplayed()
                break
            } catch (_: AssertionError) {
                if (attempt == 39) throw AssertionError("settings sheet text missing")
            }
        }
        captureDecor("reader-settings-sheet")
    }

    @Test
    fun baqaraCompletionCelebration() = runAndroidComposeUiTest<ComponentActivity> {
        val vm = viewModel()
        vm.onMushafReaderOpened()
        vm.onMushafPageQualified(49)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .height(780.dp)
                        .background(Color(0xFF0F2E1F)),
                ) {
                    AlBaqaraCompletionCelebration(
                        todayCount = vm.state.value.todayCount,
                        lifetimeCount = vm.state.value.lifetimeCount,
                        onClose = {},
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("ما شاء الله", substring = true).assertIsDisplayed()
        onNodeWithText("تقبّل الله منك", substring = true).assertIsDisplayed()
        onNodeWithText("العودة للتحدي").assertIsDisplayed()
        captureDecor("baqara-complete")
    }
}
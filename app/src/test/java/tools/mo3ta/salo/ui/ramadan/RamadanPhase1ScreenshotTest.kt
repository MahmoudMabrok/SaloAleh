package tools.mo3ta.salo.ui.ramadan

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore
import tools.mo3ta.salo.domain.ramadan.RamadanDebugOverride
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase
import tools.mo3ta.salo.domain.ramadan.ramadanSectionPhaseForStore
import tools.mo3ta.salo.presentation.RamadanPrepUiState
import tools.mo3ta.salo.presentation.ramadan.RamadanDiaryViewModel
import tools.mo3ta.salo.ramadanprep.parseRamadanPrepManifest
import tools.mo3ta.salo.ui.ramadanprep.RamadanPrepScreenContent
import tools.mo3ta.salo.ui.ramadanPreviewDebugMenu
import kotlinx.datetime.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RamadanPhase1ScreenshotTest {

    private fun store(): RamadanDiaryStore = GlobalContext.get().get()

    private fun vm(): RamadanDiaryViewModel = GlobalContext.get().get()

    @Test
    fun homeScreen() = runAndroidComposeUiTest<ComponentActivity> {
        RamadanScreenshotSeed.applyRichDemo(store(), vm())
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(1400.dp)) {
                        RamadanDiaryHost(onBack = {})
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("برنامج النهارده", substring = true).assertIsDisplayed()
        onNodeWithText("🔥", substring = true).assertIsDisplayed()
        captureToRepo(activity, "home")
    }

    @Test
    fun homeEmpty() = runAndroidComposeUiTest<ComponentActivity> {
        RamadanScreenshotSeed.applyEmptyDay(store(), vm())
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(1400.dp)) {
                        RamadanDiaryHost(onBack = {})
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("برنامج النهارده", substring = true).assertIsDisplayed()
        captureToRepo(activity, "home-empty")
    }

    @Test
    fun calendarScreen() = runAndroidComposeUiTest<ComponentActivity> {
        RamadanScreenshotSeed.applyRichDemo(store(), vm())
        vm().refresh()
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(1400.dp)) {
                        RamadanCalendarScreen(viewModel = vm(), onBack = {})
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("تقويم رمضان", substring = true).assertIsDisplayed()
        captureToRepo(activity, "calendar")
    }

    @Test
    fun remindersScreen() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(1200.dp)) {
                        RamadanRemindersScreen(viewModel = vm(), onBack = {})
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("تذكيرات رمضان", substring = true).assertIsDisplayed()
        captureToRepo(activity, "reminders")
    }

    @Test
    fun settingsScreen() = runAndroidComposeUiTest<ComponentActivity> {
        ramadanPreviewDebugMenu = false
        try {
            setContent {
                KoinContext {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Box(Modifier.width(411.dp).height(900.dp)) {
                            RamadanSettingsScreen(viewModel = vm(), onBack = {})
                        }
                    }
                }
            }
            waitForIdle()
            onNodeWithText("إعدادات يوميات رمضان", substring = true).assertIsDisplayed()
            onNodeWithText("رسمي", substring = true).assertIsDisplayed()
            captureToRepo(activity, "start-day-setting")
        } finally {
            ramadanPreviewDebugMenu = null
        }
    }

    @Test
    fun challengesEntryDimmed() = runAndroidComposeUiTest<ComponentActivity> {
        store().setDebugOverride(RamadanDebugOverride.ForceHidden)
        val phase = ramadanSectionPhaseForStore(LocalDate(2026, 1, 15), store())
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(200.dp)
                            .background(Color(0xFF1A1510))
                            .padding(16.dp),
                    ) {
                        RamadanChallengesEntryCard(
                            sectionPhase = phase,
                            onOpenDiary = {},
                            onOpenPrep = {},
                        )
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("يبدأ في رمضان", substring = true).assertIsDisplayed()
        captureToRepo(activity, "challenges-entry-dimmed")
    }

    @Test
    fun prepFromDiaryEntry() = runAndroidComposeUiTest<ComponentActivity> {
        val manifestJson = File(repoRoot(), "ramadan/prep-videos.json").readText()
        val manifest = parseRamadanPrepManifest(manifestJson)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).height(1400.dp)) {
                    RamadanPrepScreenContent(
                        state = RamadanPrepUiState(
                            loading = false,
                            manifest = manifest,
                            watchedIds = setOf("prep_placeholder_1"),
                            offlineNotice = true,
                        ),
                        onBack = {},
                        onRetry = {},
                        onVideoClick = {},
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag("ramadan_prep_screen").assertIsDisplayed()
        onNodeWithText("استعداد روحي", substring = true).assertIsDisplayed()
        captureToRepo(activity, "prep-from-entry")
    }

    @Test
    fun challengesEntryActive() = runAndroidComposeUiTest<ComponentActivity> {
        store().setDebugOverride(RamadanDebugOverride.ForceRamadanDay12)
        val phase = ramadanSectionPhaseForStore(LocalDate(2026, 3, 15), store())
        check(phase is RamadanSectionPhase.Ramadan)
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(200.dp)
                            .background(Color(0xFF1A1510))
                            .padding(16.dp),
                    ) {
                        RamadanChallengesEntryCard(
                            sectionPhase = phase,
                            onOpenDiary = {},
                            onOpenPrep = {},
                        )
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("برنامج يومك في رمضان", substring = true).assertIsDisplayed()
        captureToRepo(activity, "challenges-entry-active")
    }

    @Test
    fun eidCard() = runAndroidComposeUiTest<ComponentActivity> {
        store().setDebugOverride(tools.mo3ta.salo.domain.ramadan.RamadanDebugOverride.ForceEid)
        vm().refresh()
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(1200.dp)) {
                        RamadanEidScreen(viewModel = vm(), onBack = {})
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("يوم أتممت يوميات رمضان", substring = true).assertIsDisplayed()
        captureToRepo(activity, "eid-card")
    }

    private fun captureToRepo(act: ComponentActivity?, name: String) {
        runCatching {
            val activity = act ?: return@runCatching
            val view = activity.window.decorView
            if (view.width <= 0 || view.height <= 0) return@runCatching
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            val out = File(repoRoot(), "docs/screenshots/ramadan/phase1/$name.png")
            out.parentFile?.mkdirs()
            out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!)
        if (!File(dir, "app").isDirectory) dir = dir.parentFile!!
        return dir
    }
}
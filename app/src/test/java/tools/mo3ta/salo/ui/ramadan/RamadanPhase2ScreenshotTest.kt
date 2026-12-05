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
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore
import tools.mo3ta.salo.domain.ramadan.RamadanDebugOverride
import tools.mo3ta.salo.presentation.ramadan.RamadanDiaryViewModel
import tools.mo3ta.salo.ui.ramadanPreviewDebugMenu

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RamadanPhase2ScreenshotTest {

    private fun store(): RamadanDiaryStore = GlobalContext.get().get()

    private fun vm(): RamadanDiaryViewModel = GlobalContext.get().get()

    @Test
    fun remindersWithPrayerTimes() = runAndroidComposeUiTest<ComponentActivity> {
        val s = store()
        s.setDebugOverride(RamadanDebugOverride.ForceRamadanDay12)
        s.setPrayerCityId("cairo")
        s.setSuhoorLeadMinutes(20)
        vm().refresh()
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(1400.dp)) {
                        RamadanRemindersScreen(viewModel = vm(), onBack = {})
                    }
                }
            }
        }
        waitForIdle()
        onAllNodesWithText("مواقيت", substring = true)[0].assertIsDisplayed()
        onAllNodesWithText("الشروق", substring = true)[0].assertIsDisplayed()
        onAllNodesWithText("السحور", substring = true)[0].assertIsDisplayed()
        captureToRepo(activity, "reminders-prayer-times")
    }

    @Test
    fun cityPickerOnSettings() = runAndroidComposeUiTest<ComponentActivity> {
        ramadanPreviewDebugMenu = false
        try {
            store().setPrayerCityId("alexandria")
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
            onNodeWithText("الإسكندرية", substring = true).assertIsDisplayed()
            captureToRepo(activity, "city-picker")
        } finally {
            ramadanPreviewDebugMenu = null
        }
    }

    @Test
    fun homeLastTenAndAdhkar() = runAndroidComposeUiTest<ComponentActivity> {
        store().setDebugOverride(RamadanDebugOverride.ForceRamadanDay21)
        vm().refresh()
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(1600.dp)) {
                        RamadanDiaryHost(onBack = {})
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("أعمال العشر", substring = true).assertIsDisplayed()
        onNodeWithText("الباقيات", substring = true).assertIsDisplayed()
        captureToRepo(activity, "home-last-ten-adhkar")
    }

    @Test
    fun zakatFitrRow() = runAndroidComposeUiTest<ComponentActivity> {
        store().setDebugOverride(RamadanDebugOverride.ForceRamadanDay29)
        vm().refresh()
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(1600.dp)) {
                        RamadanDiaryHost(onBack = {})
                    }
                }
            }
        }
        waitForIdle()
        onAllNodesWithText("زكاة الفطر")[0].assertIsDisplayed()
        captureToRepo(activity, "zakat-row")
    }

    private fun captureToRepo(act: ComponentActivity?, name: String) {
        val activity = act ?: return
        val view = activity.window.decorView
        if (view.width <= 0 || view.height <= 0) return
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = File(repoRoot(), "docs/screenshots/ramadan/phase2/$name.png")
        out.parentFile?.mkdirs()
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!)
        if (!File(dir, "app").isDirectory) dir = dir.parentFile!!
        return dir
    }
}
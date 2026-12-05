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
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.datetime.LocalDate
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
import tools.mo3ta.salo.ui.ramadanPreviewDebugMenu

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RamadanPhase2ScreenshotTest {

    private fun store(): RamadanDiaryStore = GlobalContext.get().get()

    private fun seedLastTenDay(store: RamadanDiaryStore) {
        store.setDebugOverride(RamadanDebugOverride.ForceRamadanDay21)
        store.setPrayerCityId("cairo")
        store.setSuhoorLeadMinutes(20)
        RamadanScreenshotSeed.seedActiveDay(store, LocalDate(2026, 3, 12))
    }

    @Test
    fun remindersWithPrayerTimes() = runAndroidComposeUiTest<TestApplication> {
        seedLastTenDay(store())
        activity!!.setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(1400.dp)) {
                        RamadanDiaryHost(onBack = {})
                    }
                }
            }
        }
        onNodeWithText("تذكيرات", substring = true).performClick()
        onNodeWithText("مواقيت", substring = true).assertIsDisplayed()
        activity!!.capturePng("reminders-prayer-times")
    }

    @Test
    fun todayLastTenAndAdhkarLinks() = runAndroidComposeUiTest<TestApplication> {
        val s = store()
        s.setDebugOverride(RamadanDebugOverride.ForceRamadanDay21)
        RamadanScreenshotSeed.seedActiveDay(s, LocalDate(2026, 3, 12))
        activity!!.setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(1400.dp)) {
                        RamadanDiaryHost(onBack = {})
                    }
                }
            }
        }
        onNodeWithText("الباقيات", substring = true).assertIsDisplayed()
        onNodeWithText("أعمال العشر", substring = true).assertIsDisplayed()
        activity!!.capturePng("home-last-ten-adhkar")
    }

    private fun ComponentActivity.capturePng(name: String) {
        val decor = window.decorView
        val bitmap = Bitmap.createBitmap(decor.width.coerceAtLeast(1), decor.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        Canvas(bitmap).apply { decor.draw(this) }
        val out = File(repoRoot(), "docs/screenshots/ramadan/phase2/$name.png")
        out.parentFile?.mkdirs()
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir"))
        while (dir.parentFile != null && !File(dir, "settings.gradle.kts").exists()) {
            dir = dir.parentFile
        }
        return dir
    }
}
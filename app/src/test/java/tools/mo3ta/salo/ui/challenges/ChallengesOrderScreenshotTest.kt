package tools.mo3ta.salo.ui.challenges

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
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase
import tools.mo3ta.salo.ui.ChallengesScreen

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class ChallengesOrderScreenshotTest {

    @Test
    fun quranChallengeIsFirstAmongRegularChallenges() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(900.dp)) {
                        ChallengesScreen(
                            onOpenDhikrChallenge = {},
                            onOpenRamadanDiary = {},
                            onOpenRamadanPrep = {},
                            ramadanSectionPhase = RamadanSectionPhase.Hidden,
                            ramadanTeaserDaysUntil = null,
                            onOpenTenDays = {},
                            onOpenTakbeerSession = {},
                            onOpenBaqiyatChallenge = {},
                            onOpenIstighfarChallenge = {},
                            onOpenZabadChallenge = {},
                            onOpenGharsChallenge = {},
                            onOpenQuranChallenge = {},
                            onOpenAlBaqaraChallenge = {},
                            onOpenAlfHasanaChallenge = {},
                            onOpenKalimatChallenge = {},
                            onOpenHawqalaChallenge = {},
                            onOpenAhlAdhikr = {},
                            onOpenAhlAlfadl = {},
                        )
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("القرآن الكريم", substring = true).assertIsDisplayed()
        onNodeWithText("اغرس نخلة", substring = true).assertIsDisplayed()
        val quranTop =
            onNodeWithText("القرآن الكريم", substring = true).fetchSemanticsNode().boundsInRoot.top
        val gharsTop =
            onNodeWithText("اغرس نخلة", substring = true).fetchSemanticsNode().boundsInRoot.top
        assertTrue(quranTop < gharsTop, "Quran challenge card should appear above Ghars in the list")

        captureToRepo(activity, "challenges-quran-first")
    }

    private fun captureToRepo(act: ComponentActivity?, name: String) {
        val activity = act ?: return
        val view = activity.window.decorView
        if (view.width <= 0 || view.height <= 0) return
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = File(repoRoot(), "docs/screenshots/challenges-order/$name.png")
        out.parentFile?.mkdirs()
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!)
        if (!File(dir, "app").isDirectory) dir = dir.parentFile!!
        return dir
    }
}
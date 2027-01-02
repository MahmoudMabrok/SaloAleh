package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.domain.MushafPageCreditFeedback

/** PNGs for the PR `pr-media` branch (see test output dir name). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class MushafPageLettersPrScreenshotTest {

    private fun repoRoot(): File {
        val dir = File(System.getProperty("user.dir")!!)
        return if (File(dir, "settings.gradle.kts").exists()) dir else checkNotNull(dir.parentFile)
    }

    private fun outDir(): File = File(repoRoot(), "build/pr-media-staging").apply { mkdirs() }

    private fun AndroidComposeUiTest<ComponentActivity>.captureDecor(name: String) {
        val view = checkNotNull(activity).window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        File(outDir(), name).outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test
    fun settingsPageLettersToggle() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(820.dp)
                            .background(mushafColors(darkPaper = true).paper),
                    ) {
                        MushafReaderSettingsPanel(paperIsDark = true, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithTag("settings_mushaf_page_letters").assertIsDisplayed()
        onNodeWithText("عرض عدد الحروف بعد كل صفحة", substring = false).assertIsDisplayed()
        captureDecor("mushaf-settings-page-letters-toggle.png")
    }

    @Test
    fun pageLettersIntroDialog() = runAndroidComposeUiTest<ComponentActivity> {
        runBlocking(Dispatchers.Default) {
            GlobalContext.get().get<MushafReaderPreferences>().darkPaper = true
        }
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(780.dp)
                            .background(mushafColors(darkPaper = true).paper),
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(mushafPageLettersIntroScrim(darkPaper = true)),
                        )
                        MushafPageLettersIntroCard(
                            onOpenSettings = {},
                            onDismiss = {},
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                        )
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithTag(MUSHAF_PAGE_LETTERS_INTRO_TAG).assertIsDisplayed()
        captureDecor("mushaf-page-letters-intro.png")
    }

    @Test
    fun mushafPageWithLettersChip() = runAndroidComposeUiTest<ComponentActivity> {
        runBlocking(Dispatchers.Default) {
            val prefs = GlobalContext.get().get<MushafReaderPreferences>()
            prefs.darkPaper = true
            prefs.pageCurl = false
        }
        val colors = mushafColors(darkPaper = true)
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(780.dp)
                            .background(colors.paper),
                    ) {
                        MushafReaderBody(
                            startPage = 1,
                            showSettingsChrome = false,
                            tapTurnOnboardingOverride = false,
                            pageLettersIntroOverride = false,
                            modifier = Modifier.fillMaxSize(),
                        )
                        MushafPageCreditToast(
                            feedback = MushafPageCreditFeedback.PageLetters(
                                pageLetters = 139,
                                todayLetters = 3210,
                            ),
                            visible = true,
                            darkPaper = true,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
        waitForIdle()
        mainClock.advanceTimeBy(2_000)
        waitForIdle()
        onNodeWithTag(MUSHAF_PAGE_CREDIT_TOAST_TAG).assertIsDisplayed()
        onNodeWithText("أحسنت، ١٣٩ حرفًا، واليوم ٣٬٢١٠", substring = false).assertIsDisplayed()
        captureDecor("mushaf-page-with-letters-chip.png")
    }

    @Test
    fun milestoneNoLetterChip() = runAndroidComposeUiTest<ComponentActivity> {
        runBlocking(Dispatchers.Default) {
            val prefs = GlobalContext.get().get<MushafReaderPreferences>()
            prefs.darkPaper = true
            prefs.pageCurl = false
        }
        val colors = mushafColors(darkPaper = true)
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(780.dp)
                            .background(colors.paper),
                    ) {
                        MushafReaderBody(
                            startPage = 1,
                            showSettingsChrome = false,
                            tapTurnOnboardingOverride = false,
                            pageLettersIntroOverride = false,
                            modifier = Modifier.fillMaxSize(),
                        )
                        MushafPageCreditToast(
                            feedback = MushafPageCreditFeedback.DailyMilestone(5),
                            visible = true,
                            darkPaper = true,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 20.dp),
                        )
                    }
                }
            }
        }
        waitForIdle()
        mainClock.advanceTimeBy(2_000)
        waitForIdle()
        onNodeWithTag(MUSHAF_PAGE_CREDIT_TOAST_TAG).assertIsDisplayed()
        onNodeWithText("أحسنت! ٥ صفحات، بداية مباركة", substring = false).assertIsDisplayed()
        captureDecor("mushaf-milestone-five-only.png")
    }
}
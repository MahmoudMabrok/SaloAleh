package tools.mo3ta.salo.ui.ramadan

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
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
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase
import tools.mo3ta.salo.domain.ramadan.RamadanYearSummary
import tools.mo3ta.salo.domain.ramadan.ramadanSectionPhaseForStore
import tools.mo3ta.salo.presentation.ramadan.RamadanDiaryViewModel
import tools.mo3ta.salo.ui.ChallengesScreen

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RamadanPhase3ScreenshotTest {

    private fun store(): RamadanDiaryStore = GlobalContext.get().get()

    private fun vm(): RamadanDiaryViewModel = GlobalContext.get().get()

    @Test
    fun teaserSevenDaysLeft() = runAndroidComposeUiTest<ComponentActivity> {
        store().setDebugOverride(RamadanDebugOverride.ForceHidden)
        val phase = ramadanSectionPhaseForStore(LocalDate(2026, 1, 15), store())
        check(phase is RamadanSectionPhase.Hidden)
        setContent {
            challengesScreenPreview(phase = phase, teaserDays = 7)
        }
        waitForIdle()
        onNodeWithText("رمضان قرب", substring = true).assertIsDisplayed()
        onNodeWithText("باقي ٧ أيام", substring = true).assertIsDisplayed()
        onNodeWithText("شوف فيديوهات الاستعداد", substring = true).assertIsDisplayed()
        captureToRepo(activity, "teaser-7-days")
    }

    @Test
    fun teaserOneDayLeft() = runAndroidComposeUiTest<ComponentActivity> {
        store().setDebugOverride(RamadanDebugOverride.ForceHidden)
        val phase = ramadanSectionPhaseForStore(LocalDate(2026, 1, 15), store())
        check(phase is RamadanSectionPhase.Hidden)
        setContent {
            challengesScreenPreview(phase = phase, teaserDays = 1)
        }
        waitForIdle()
        onNodeWithText("رمضان بكره إن شاء الله", substring = true).assertIsDisplayed()
        captureToRepo(activity, "teaser-1-day")
    }

    @Test
    fun prepCardOutsideTeaserWindow() = runAndroidComposeUiTest<ComponentActivity> {
        store().setDebugOverride(RamadanDebugOverride.ForceHidden)
        val phase = ramadanSectionPhaseForStore(LocalDate(2026, 1, 15), store())
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(220.dp)
                            .background(Color(0xFF1A1510))
                            .padding(16.dp),
                    ) {
                        RamadanChallengesEntryCard(
                            sectionPhase = phase,
                            onOpenDiary = {},
                            onOpenPrep = {},
                            teaserDaysUntil = null,
                        )
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("يبدأ في رمضان", substring = true).assertIsDisplayed()
        onNodeWithText("رمضان قرب", substring = true).assertDoesNotExist()
        captureToRepo(activity, "prep-card-outside-window")
    }

    @Test
    fun yearsHistory() = runAndroidComposeUiTest<ComponentActivity> {
        val s = store()
        s.appendYearSummary(
            RamadanYearSummary(
                hijriYear = 1447,
                completedProgramDays = 24,
                longestStreak = 18,
                charityDays = 20,
                pagesRead = 604,
                khatmaDone = true,
                salawatMonth = 12_400,
                archivedAtEpochDay = 20_000L,
                ramadanLength = 30,
                averageDailyScore = 7.5,
            ),
        )
        vm().refresh()
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(411.dp).height(900.dp)) {
                        RamadanHistoryScreen(viewModel = vm(), onBack = {})
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("سجل رمضان", substring = true).assertIsDisplayed()
        onAllNodesWithText("أيام البرنامج", substring = true)[0].assertIsDisplayed()
        captureToRepo(activity, "years-history")
    }

    @androidx.compose.runtime.Composable
    private fun challengesScreenPreview(phase: RamadanSectionPhase, teaserDays: Int?) {
        KoinContext {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).height(1400.dp)) {
                    ChallengesScreen(
                        onOpenDhikrChallenge = {},
                        onOpenRamadanDiary = {},
                        onOpenRamadanPrep = {},
                        ramadanSectionPhase = phase,
                        ramadanTeaserDaysUntil = teaserDays,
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

    private fun captureToRepo(act: ComponentActivity?, name: String) {
        val activity = act ?: return
        val view = activity.window.decorView
        if (view.width <= 0 || view.height <= 0) return
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = File(repoRoot(), "docs/screenshots/ramadan/phase3/$name.png")
        out.parentFile?.mkdirs()
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!)
        if (!File(dir, "app").isDirectory) dir = dir.parentFile!!
        return dir
    }
}
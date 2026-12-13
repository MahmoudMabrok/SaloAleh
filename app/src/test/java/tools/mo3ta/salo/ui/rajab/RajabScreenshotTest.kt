package tools.mo3ta.salo.ui.rajab

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.rajab.RajabAdhkarPeriod
import tools.mo3ta.salo.domain.rajab.RAJAB_SALAWAT_DAILY_TARGET
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.presentation.RajabWorksUiState
import tools.mo3ta.salo.presentation.RamadanPrepUiState
import tools.mo3ta.salo.ramadanprep.parseRamadanPrepManifest
import tools.mo3ta.salo.ui.PrMediaScreenshotPaths
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard
import tools.mo3ta.salo.ui.ramadanprep.RamadanPrepScreenContent

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RajabScreenshotTest {

    private fun repoRoot(): File =
        File(System.getProperty("user.dir")!!).let { if (it.name == "app") it.parentFile!! else it }

    private val prepManifest by lazy {
        parseRamadanPrepManifest(File(repoRoot(), "ramadan/prep-videos.json").readText())
    }

    private val rajabToday = LocalDate(2026, 12, 13)

    private fun demoRajabState() = RajabWorksUiState(
        visible = true,
        teaserOnChallenges = true,
        today = rajabToday,
        khatmaReadCount = 88,
        khatmaTodayNew = 6,
        khatmaWirdTarget = 10,
        khatmaWirdDone = false,
        khatmaRajabPagesPreview = 5,
        khatmaGoalIsRajabEnd = false,
        alBaqaraToday = 1,
        alBaqaraDone = true,
        salawatToday = 620,
        salawatDone = false,
        adhkarMorningDone = true,
        adhkarEveningDone = false,
        communityCounts = mapOf(
            RajabWirdId.KhatmaWird to 37,
            RajabWirdId.Salawat1000 to 128,
        ),
    )

    @Test
    fun ramadanPrep_rajabWorksSection() = runAndroidComposeUiTest<ComponentActivity> {
        val rajab = demoRajabState()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).height(1200.dp)) {
                    RamadanPrepScreenContent(
                        state = RamadanPrepUiState(loading = false, manifest = prepManifest),
                        onBack = {},
                        onRetry = {},
                        onItemClick = {},
                        rajabSection = {
                            RajabWorksSection(
                                state = rajab,
                                onOpenKhatma = {},
                                onOpenAlBaqara = {},
                                onOpenSalawat = {},
                                onOpenAdhkar = {},
                                onApplyRajabKhatmaGoal = {},
                                showRajabKhatmaCta = true,
                            )
                        },
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("أعمال رجب").assertIsDisplayed()
        onNodeWithTag(RajabWorksTags.SECTION).assertIsDisplayed()
        activity!!.capturePng("ramadan-prep-rajab-works.png")
    }

    @Test
    fun dailyWirdCard_notAttested() = runAndroidComposeUiTest<ComponentActivity> {
        val today = rajabToday
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).padding(16.dp)) {
                    DailyWirdCompletionCard(
                        badgeLabel = "خ",
                        title = "ختمة رجب",
                        dateLine = formatRajabWirdDateLine(today),
                        communityCount = 37,
                        objectiveDone = true,
                        attested = false,
                        onAttest = {},
                        onShare = {},
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag("daily_wird_attest_button").assertIsDisplayed()
        activity!!.capturePng("daily-wird-card-ready-to-attest.png")
    }

    @Test
    fun dailyWirdCard_attested() = runAndroidComposeUiTest<ComponentActivity> {
        val today = rajabToday
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).padding(16.dp)) {
                    DailyWirdCompletionCard(
                        badgeLabel = "ص",
                        title = "الصلاة على النبي",
                        dateLine = formatRajabWirdDateLine(today),
                        communityCount = 128,
                        objectiveDone = true,
                        attested = true,
                        onAttest = {},
                        onShare = {},
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag("daily_wird_done_box").assertIsDisplayed()
        activity!!.capturePng("daily-wird-card-attested.png")
    }

    @Test
    fun challengesTeaser() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).padding(16.dp)) {
                    RajabChallengesTeaserCard(onOpenRamadanPrep = {})
                }
            }
        }
        waitForIdle()
        onNodeWithTag("rajab_challenges_teaser").assertIsDisplayed()
        activity!!.capturePng("challenges-rajab-teaser.png")
    }

    @Test
    fun rajabWorks_progressLines() = runAndroidComposeUiTest<ComponentActivity> {
        val rajab = demoRajabState().copy(
            salawatToday = RAJAB_SALAWAT_DAILY_TARGET,
            salawatDone = true,
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).padding(16.dp)) {
                    RajabWorksSection(
                        state = rajab,
                        onOpenKhatma = {},
                        onOpenAlBaqara = {},
                        onOpenSalawat = {},
                        onOpenAdhkar = {},
                        onApplyRajabKhatmaGoal = {},
                        showRajabKhatmaCta = true,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText(RAJAB_SALAWAT_DAILY_TARGET.toArabicDigits(), substring = true).assertIsDisplayed()
        activity!!.capturePng("rajab-works-section.png")
    }

    private fun ComponentActivity.capturePng(filename: String) {
        val view = window.decorView
        assertTrue(view.width > 0)
        assertTrue(view.height > 0)
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = File(PrMediaScreenshotPaths.outputDir(), filename)
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(out.exists())
        assertTrue(out.length() > 4_000)
    }
}
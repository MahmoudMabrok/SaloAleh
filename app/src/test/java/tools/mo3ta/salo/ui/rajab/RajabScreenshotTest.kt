package tools.mo3ta.salo.ui.rajab

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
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
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.domain.rajab.hijriWeekdayLabelArabic
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.presentation.RajabWorksUiState
import tools.mo3ta.salo.data.rajab.RajabAdhkarCatalog
import tools.mo3ta.salo.data.rajab.RajabAdhkarPeriod
import tools.mo3ta.salo.ui.PrMediaScreenshotPaths
import tools.mo3ta.salo.ui.components.DailyWirdCardTags
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_adhkar_screen_title
import tools.mo3ta.salo.generated.resources.rajab_adhkar_tab_evening
import tools.mo3ta.salo.generated.resources.rajab_adhkar_tab_morning

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RajabScreenshotTest {

    private fun repoRoot(): File =
        File(System.getProperty("user.dir")!!).let { if (it.name == "app") it.parentFile!! else it }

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
            RajabWirdId.AlBaqara to 52,
            RajabWirdId.Salawat1000 to 128,
        ),
    )

    @Test
    fun ramadanPrep_rajabWorksSection() = runAndroidComposeUiTest<ComponentActivity> {
        val rajab = demoRajabState()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(Modifier.width(411.dp).padding(16.dp)) {
                    Text(
                        "الاستعداد لرمضان",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color(0xFF1F4D3A),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    )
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
        onNodeWithText("أعمال رجب").assertIsDisplayed()
        activity!!.captureContentPng("ramadan-prep-rajab-works.png")
    }

    @Test
    fun rajabWorksSection_only() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).padding(16.dp)) {
                    RajabWorksSection(
                        state = demoRajabState(),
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
        activity!!.captureContentPng("rajab-works-section.png")
    }

    @Test
    fun dailyWirdCard_salawat_attested() = runAndroidComposeUiTest<ComponentActivity> {
        val today = rajabToday
        val weekday = hijriWeekdayLabelArabic(today)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).padding(16.dp)) {
                    DailyWirdCompletionCard(
                        badgeLabel = "الصلاة على النبي ﷺ",
                        title = "ورد الصلاة على النبي ﷺ يوم $weekday",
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
        onNodeWithTag(DailyWirdCardTags.DONE_BOX).assertIsDisplayed()
        activity!!.captureContentPng("daily-wird-card-salawat-attested.png")
    }

    @Test
    fun dailyWirdCard_alBaqara_ready() = runAndroidComposeUiTest<ComponentActivity> {
        val today = rajabToday
        val weekday = hijriWeekdayLabelArabic(today)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).padding(16.dp)) {
                    DailyWirdCompletionCard(
                        badgeLabel = "سورة البقرة",
                        title = "ورد قراءة سورة البقرة يوم $weekday",
                        dateLine = formatRajabWirdDateLine(today),
                        communityCount = 52,
                        objectiveDone = true,
                        attested = false,
                        onAttest = {},
                        onShare = {},
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(DailyWirdCardTags.ATTEST_BUTTON).assertIsDisplayed()
        activity!!.captureContentPng("daily-wird-card-albaqara.png")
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
        activity!!.captureContentPng("challenges-rajab-teaser.png")
    }

    @Test
    fun adhkarMorningScreen() = runAndroidComposeUiTest<ComponentActivity> {
        val today = rajabToday
        val weekday = hijriWeekdayLabelArabic(today)
        val items = RajabAdhkarCatalog.forPeriod(RajabAdhkarPeriod.Morning)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(Color(0xFFF4F8F6))
                        .testTag("rajab_adhkar_screen"),
                ) {
                    Text(
                        stringResource(Res.string.rajab_adhkar_screen_title),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp),
                    )
                    TabRow(selectedTabIndex = 0) {
                        Tab(selected = true, onClick = {}, text = { Text(stringResource(Res.string.rajab_adhkar_tab_morning)) })
                        Tab(selected = false, onClick = {}, text = { Text(stringResource(Res.string.rajab_adhkar_tab_evening)) })
                    }
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        DailyWirdCompletionCard(
                            badgeLabel = "أذكار الصباح",
                            title = "ورد أذكار الصباح يوم $weekday",
                            dateLine = formatRajabWirdDateLine(today),
                            communityCount = 84,
                            objectiveDone = false,
                            attested = false,
                            onAttest = {},
                            onShare = {},
                        )
                        items.take(3).forEach { item ->
                            Surface(shape = RoundedCornerShape(12.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(item.text, fontSize = 16.sp, lineHeight = 26.sp)
                                    Text(item.source, fontSize = 12.sp, color = Color(0xFF6B7C76), modifier = Modifier.padding(top = 8.dp))
                                    Text(
                                        "٠ / ${item.targetCount.toArabicDigits()}",
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("قُلْ هُوَ اللَّهُ أَحَدٌ", substring = true).assertIsDisplayed()
        activity!!.captureContentPng("rajab-adhkar-morning.png")
    }

    private fun ComponentActivity.captureContentPng(filename: String) {
        val content: View = window.decorView.findViewById(android.R.id.content)
        assertTrue(content.width > 0)
        assertTrue(content.height > 0)
        val bitmap = Bitmap.createBitmap(content.width, content.height, Bitmap.Config.ARGB_8888)
        content.draw(Canvas(bitmap))
        val out = File(PrMediaScreenshotPaths.outputDir(), filename)
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(out.length() > 4_000)
    }
}
package tools.mo3ta.salo.ui.rajab

import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.View.MeasureSpec
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.runAndroidComposeUiTest
import kotlin.math.roundToInt
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.rajab.RajabAdhkarCatalog
import tools.mo3ta.salo.data.rajab.RajabAdhkarPeriod
import tools.mo3ta.salo.domain.rajab.HIJRI_MONTH_RAJAB
import tools.mo3ta.salo.domain.rajab.RAJAB_SALAWAT_DAILY_TARGET
import tools.mo3ta.salo.domain.rajab.RajabFinisher
import tools.mo3ta.salo.domain.rajab.RajabFinishersSnapshot
import tools.mo3ta.salo.domain.rajab.RajabPrepMonthStatsSnapshot
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.RajabWirdMonthLineStats
import tools.mo3ta.salo.domain.rajab.formatLongArabicIndicGrouped
import tools.mo3ta.salo.domain.rajab.formatRajabKhatmaDailyProgress
import tools.mo3ta.salo.domain.rajab.firstDayOfShabanGregorian
import tools.mo3ta.salo.domain.rajab.formatFirstShabanHijriLine
import tools.mo3ta.salo.domain.rajab.formatGregorianDateLine
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.domain.rajab.shabanHijriYearForPrep
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.bottom_nav_achievements
import tools.mo3ta.salo.generated.resources.bottom_nav_articles
import tools.mo3ta.salo.generated.resources.bottom_nav_challenges
import tools.mo3ta.salo.generated.resources.bottom_nav_mohamed_lovers
import tools.mo3ta.salo.generated.resources.bottom_nav_settings
import tools.mo3ta.salo.generated.resources.challenges_title
import tools.mo3ta.salo.generated.resources.ramadan_prep_title
import tools.mo3ta.salo.generated.resources.rajab_adhkar_screen_title
import tools.mo3ta.salo.generated.resources.rajab_adhkar_tab_evening
import tools.mo3ta.salo.generated.resources.rajab_adhkar_tab_morning
import tools.mo3ta.salo.generated.resources.rajab_albaqara_title
import tools.mo3ta.salo.generated.resources.khatma_continue_last
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_show_sadaqa_total
import tools.mo3ta.salo.generated.resources.rajab_deed_attest_cta
import tools.mo3ta.salo.generated.resources.rajab_deed_detail_title
import tools.mo3ta.salo.generated.resources.rajab_deed_tab_sadaqah
import tools.mo3ta.salo.generated.resources.rajab_deed_tab_silat_rahim
import tools.mo3ta.salo.generated.resources.rajab_qiyam_attest_cta
import tools.mo3ta.salo.generated.resources.rajab_qiyam_hadith
import tools.mo3ta.salo.generated.resources.rajab_qiyam_hadith_sanad
import tools.mo3ta.salo.generated.resources.rajab_qiyam_screen_title
import tools.mo3ta.salo.generated.resources.rajab_sadaqa_amount_hint
import tools.mo3ta.salo.generated.resources.rajab_wird_open_challenge
import tools.mo3ta.salo.generated.resources.rajab_khatma_progress
import tools.mo3ta.salo.generated.resources.rajab_khatma_title
import tools.mo3ta.salo.generated.resources.rajab_salawat_progress
import tools.mo3ta.salo.generated.resources.rajab_salawat_title
import tools.mo3ta.salo.domain.rajab.RajabPrepMonth
import tools.mo3ta.salo.domain.rajab.RajabSadaqaCardSnapshot
import tools.mo3ta.salo.presentation.RajabWorksUiState
import tools.mo3ta.salo.presentation.sadaqaCardFor
import tools.mo3ta.salo.ui.PrMediaScreenshotPaths
import tools.mo3ta.salo.ui.components.DailyWirdCardTags
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard
import tools.mo3ta.salo.ui.components.DailyWirdShareCard
import tools.mo3ta.salo.ui.components.DailyWirdShareCardTags
import androidx.compose.ui.test.onNodeWithTag
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.rajab.RajabWorksCoachPhase
import tools.mo3ta.salo.ui.rajab.RajabWorksCoachLayer
import tools.mo3ta.salo.ui.rajab.RajabWorksTags
import tools.mo3ta.salo.ui.rajab.ShabanWorksSection
import tools.mo3ta.salo.ui.rajab.rememberCoachMarkTarget
import tools.mo3ta.salo.rajab.RajabWorksCoachTags
import tools.mo3ta.salo.ui.ramadan.RamadanChallengesEntryCard
import tools.mo3ta.salo.ui.rajab.formatRajabAmountLabel
import tools.mo3ta.salo.ui.toArabicIndicDigits
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RajabScreenshotTest {

    private companion object {
        const val SCREENSHOT_ROOT_TAG = "rajab_screenshot_root"
    }

    private val rajabToday = LocalDate(2026, 12, 13)

    private val shabanToday = LocalDate(2027, 2, 5)

    private val shabanOpensForDemo: Pair<String, String> by lazy {
        val year = checkNotNull(shabanHijriYearForPrep(rajabToday)) {
            "Rajab screenshot fixture must be in Rajab/Shaʿbān prep season"
        }
        formatFirstShabanHijriLine(year) to formatGregorianDateLine(firstDayOfShabanGregorian(year))
    }

    private val demoFinisherArabicNames = listOf(
        "محمود", "أحمد", "خالد", "سارة", "نور", "ياسمين", "فاطمة", "عمر", "لينا", "حسن",
        "مريم", "إبراهيم", "زينب", "مصطفى", "هدى", "كريم", "آية", "طارق", "دينا", "سامي",
        "رانيا", "يوسف", "سلمى", "باسم", "نادية",
    )

    private fun demoCommunityFinishers(): RajabFinishersSnapshot {
        val khatma = demoFinisherArabicNames.mapIndexed { i, name ->
            RajabFinisher(name = name, country = if (i % 2 == 0) "EG" else "SA")
        }
        return RajabFinishersSnapshot(
            byType = mapOf(
                RajabWirdId.KhatmaWird to khatma,
                RajabWirdId.AlBaqara to listOf(
                    RajabFinisher("سارة", "EG"),
                    RajabFinisher("نور", "SA"),
                ),
                RajabWirdId.Salawat1000 to listOf(RajabFinisher("خالد", "EG")),
                RajabWirdId.AdhkarMorning to listOf(
                    RajabFinisher("ياسمين", "EG"),
                    RajabFinisher("هدى", "SA"),
                ),
                RajabWirdId.AdhkarEvening to listOf(RajabFinisher("طارق", "EG")),
                RajabWirdId.Sadaqah to listOf(
                    RajabFinisher("8B55B4", "EG"),
                    RajabFinisher("40CFF9", "SA"),
                ),
                RajabWirdId.QiyamLayl to listOf(RajabFinisher("خالد", "EG")),
                RajabWirdId.SilatRahim to listOf(RajabFinisher("ليلى", "EG")),
            ),
        )
    }

    private fun demoRajabState(
        shabanUnlocked: Boolean = false,
        withFinishers: Boolean = false,
    ) = demoRajabStateAttested(shabanUnlocked = shabanUnlocked, withFinishers = withFinishers)

    private fun demoRajabStateAttested(
        shabanUnlocked: Boolean = false,
        withFinishers: Boolean = false,
        attestedWirdIds: Set<RajabWirdId> = setOf(RajabWirdId.Sadaqah),
    ) = RajabWorksUiState(
        visible = true,
        teaserOnChallenges = false,
        showRajabSection = true,
        showShabanSection = true,
        shabanUnlocked = shabanUnlocked,
        shabanOpensOnHijriLine = shabanOpensForDemo.first,
        shabanOpensOnGregorianLine = shabanOpensForDemo.second,
        today = rajabToday,
        khatmaReadCount = 88,
        khatmaTodayNew = 6,
        khatmaWirdTarget = 10,
        khatmaWirdDone = false,
        khatmaRajabPagesPreview = 5,
        khatmaDistinctPagesRajabMonth = 45,
        khatmaDistinctPagesShabanMonth = 45,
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
            RajabWirdId.AdhkarMorning to 84,
            RajabWirdId.Sadaqah to 41,
            RajabWirdId.SilatRahim to 17,
            RajabWirdId.QiyamLayl to 29,
        ),
        sadaqaDailyTotal = 1_500,
        communitySadaqaTodayTotal = 125_000,
        communitySadaqaMonthTotal = 890_000,
        sadaqaRajabCard = RajabSadaqaCardSnapshot(
            hijriMonthLabel = "شهر رجب",
            personalMonthTotal = 4_200,
            communityMonthTotal = 890_000,
        ),
        sadaqaShabanCard = RajabSadaqaCardSnapshot(
            hijriMonthLabel = "شهر شعبان",
            personalMonthTotal = 0,
            communityMonthTotal = 0,
        ),
        communityFinishers = if (withFinishers) demoCommunityFinishers() else RajabFinishersSnapshot(),
        attestedWirdIds = attestedWirdIds,
    )

    private fun ComponentActivity.applyNightMode(night: Boolean) {
        val res = resources
        val config = Configuration(res.configuration)
        config.uiMode = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
            if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
        @Suppress("DEPRECATION")
        res.updateConfiguration(config, res.displayMetrics)
    }

    @Composable
    private fun RajabScreenshotTheme(dark: Boolean, content: @Composable () -> Unit) {
        val scheme = if (dark) darkColorScheme() else lightColorScheme()
        MaterialTheme(colorScheme = scheme) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .testTag(SCREENSHOT_ROOT_TAG)
                        .width(411.dp)
                        .wrapContentHeight()
                        .background(RajabUiTheme.pageBackground())
                        .padding(16.dp),
                ) {
                    content()
                }
            }
        }
    }

    private fun Bitmap.cropTrailingBlank(tolerance: Int = 12): Bitmap {
        val width = this.width
        val height = this.height
        if (width <= 0 || height <= 0) return this
        val ref = getPixel(0, 0)
        var lastContentRow = 0
        for (y in 0 until height) {
            var rowHasInk = false
            var x = 0
            while (x < width) {
                if (colorDiff(getPixel(x, y), ref) > tolerance) {
                    rowHasInk = true
                    break
                }
                x += 4
            }
            if (rowHasInk) lastContentRow = y
        }
        val cropBottom = (lastContentRow + 24).coerceIn(1, height)
        return if (cropBottom >= height) this else Bitmap.createBitmap(this, 0, 0, width, cropBottom)
    }

    private fun colorDiff(a: Int, b: Int): Int {
        val ar = android.graphics.Color.red(a) - android.graphics.Color.red(b)
        val ag = android.graphics.Color.green(a) - android.graphics.Color.green(b)
        val ab = android.graphics.Color.blue(a) - android.graphics.Color.blue(b)
        return kotlin.math.abs(ar) + kotlin.math.abs(ag) + kotlin.math.abs(ab)
    }

    private fun AndroidComposeUiTest<ComponentActivity>.captureRajabPng(baseName: String, dark: Boolean) {
        val suffix = if (dark) "dark" else "light"
        val filename = if (baseName.endsWith(".png")) {
            baseName.removeSuffix(".png") + "-$suffix.png"
        } else {
            "$baseName-$suffix.png"
        }
        val node = onNodeWithTag(SCREENSHOT_ROOT_TAG)
        val bitmap = runCatching {
            node.captureToImage().asAndroidBitmap()
        }.getOrElse {
            val bounds = node.fetchSemanticsNode().boundsInRoot
            val content: View = checkNotNull(activity).window.decorView.findViewById(android.R.id.content)
            val full = Bitmap.createBitmap(content.width, content.height, Bitmap.Config.ARGB_8888)
            content.draw(Canvas(full))
            val left = bounds.left.toInt().coerceIn(0, full.width)
            val top = bounds.top.toInt().coerceIn(0, full.height)
            val right = bounds.right.toInt().coerceIn(left + 1, full.width)
            val bottom = bounds.bottom.toInt().coerceIn(top + 1, full.height)
            Bitmap.createBitmap(full, left, top, right - left, bottom - top)
        }
        val cropped = bitmap.cropTrailingBlank()
        val out = File(PrMediaScreenshotPaths.outputDir(), filename)
        out.outputStream().use { cropped.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue("PNG too small: ${out.absolutePath}", out.length() > 4_000)
        assertTrue(
            "Screenshot too tall (likely uncropped): ${cropped.height}px",
            cropped.height < 2_200,
        )
    }

    private fun screenshotFileName(baseName: String, dark: Boolean): String {
        val suffix = if (dark) "dark" else "light"
        return if (baseName.endsWith(".png")) {
            baseName.removeSuffix(".png") + "-$suffix.png"
        } else {
            "$baseName-$suffix.png"
        }
    }

    /** Crops decor to card bounds ± share margin (matches production W + 2×margin sizing). */
    private fun AndroidComposeUiTest<ComponentActivity>.captureRajabCertificateShareBitmap(): Bitmap {
        ensureWindowFitsTag(RajabMonthCertificateCardTags.SHARE_CAPTURE_ROOT)
        ensureWindowFitsTag(RajabMonthCertificateCardTags.CARD)
        waitForIdle()
        val cardBounds = onNodeWithTag(RajabMonthCertificateCardTags.CARD).getUnclippedBoundsInRoot()
        val activity = checkNotNull(activity)
        val density = activity.resources.displayMetrics.density
        val marginPx =
            (RajabMonthCertificateShareBitmapPadding.value * density).roundToInt()
        val decor = activity.window.decorView
        val full = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(full))
        val left =
            (cardBounds.left.value * density).roundToInt()
                .minus(marginPx)
                .coerceIn(0, full.width - 1)
        val top =
            (cardBounds.top.value * density).roundToInt()
                .minus(marginPx)
                .coerceIn(0, full.height - 1)
        val width =
            ((cardBounds.right - cardBounds.left).value * density).roundToInt()
                .plus(marginPx * 2)
                .coerceIn(1, full.width - left)
        val height =
            ((cardBounds.bottom - cardBounds.top).value * density).roundToInt()
                .plus(marginPx * 2)
                .coerceIn(1, full.height - top)
        return Bitmap.createBitmap(full, left, top, width, height)
    }

    private fun AndroidComposeUiTest<ComponentActivity>.ensureWindowFitsTag(tag: String) {
        val bounds = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        val activity = checkNotNull(activity)
        val density = activity.resources.displayMetrics.density
        val padPx = (12 * density).roundToInt()
        val neededHeightPx = ((bounds.bottom.value * density) + padPx * 2).roundToInt()
        val neededWidthPx =
            ((bounds.right.value * density) + padPx * 2).roundToInt().coerceAtLeast(activity.window.decorView.width)
        val decor = activity.window.decorView
        if (decor.height < neededHeightPx || decor.width < neededWidthPx) {
            activity.window.setLayout(neededWidthPx, neededHeightPx)
            decor.measure(
                MeasureSpec.makeMeasureSpec(neededWidthPx, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(neededHeightPx, MeasureSpec.EXACTLY),
            )
            decor.layout(0, 0, neededWidthPx, neededHeightPx)
        }
    }

    private fun AndroidComposeUiTest<ComponentActivity>.captureTagPng(
        baseName: String,
        dark: Boolean,
        tag: String,
        maxHeightPx: Int = 2_400,
        verifyBitmap: (Bitmap) -> Unit = {},
    ) {
        ensureWindowFitsTag(tag)
        waitForIdle()
        val node = onNodeWithTag(tag)
        node.assertIsDisplayed()
        val bounds = node.getUnclippedBoundsInRoot()
        val activity = checkNotNull(activity)
        val density = activity.resources.displayMetrics.density
        val padPx = (12 * density).roundToInt()
        val decor = activity.window.decorView
        val bitmap = runCatching {
            node.captureToImage().asAndroidBitmap()
        }.getOrElse {
            val view = decor
            assertTrue(view.width > 0)
            assertTrue(view.height > 0)
            val full = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(full))
            val left = (bounds.left.value * density - padPx).roundToInt().coerceIn(0, full.width)
            val top = (bounds.top.value * density - padPx).roundToInt().coerceIn(0, full.height)
            val right = (bounds.right.value * density + padPx).roundToInt().coerceIn(left + 1, full.width)
            val bottom = (bounds.bottom.value * density + padPx).roundToInt().coerceIn(top + 1, full.height)
            Bitmap.createBitmap(full, left, top, right - left, bottom - top)
        }
        assertTrue(
            "Screenshot too tall (likely uncropped): ${bitmap.height}px tag=$tag",
            bitmap.height < maxHeightPx,
        )
        verifyBitmap(bitmap)
        val out = File(PrMediaScreenshotPaths.outputDir(), screenshotFileName(baseName, dark))
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue("PNG too small: ${out.absolutePath}", out.length() > 4_000)
    }

    private fun rajabScreenshot(
        baseName: String,
        dark: Boolean,
        cropTag: String? = null,
        maxHeightPx: Int = 2_400,
        wrapInScreenshotTheme: Boolean = true,
        afterIdle: AndroidComposeUiTest<ComponentActivity>.() -> Unit = {},
        verifyCapturedBitmap: (Bitmap) -> Unit = {},
        content: @Composable () -> Unit,
    ) = runAndroidComposeUiTest<ComponentActivity> {
        activity!!.applyNightMode(dark)
        setContent {
            if (wrapInScreenshotTheme) {
                RajabScreenshotTheme(dark = dark, content = content)
            } else {
                val scheme = if (dark) darkColorScheme() else lightColorScheme()
                MaterialTheme(colorScheme = scheme) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        content()
                    }
                }
            }
        }
        waitForIdle()
        if (cropTag != null) {
            ensureWindowFitsTag(cropTag)
            waitForIdle()
        }
        afterIdle()
        if (cropTag != null) {
            captureTagPng(
                baseName,
                dark = dark,
                tag = cropTag,
                maxHeightPx = maxHeightPx,
                verifyBitmap = verifyCapturedBitmap,
            )
        } else {
            captureRajabPng(baseName, dark = dark)
        }
    }

    @Composable
    private fun RajabCoachScreenshotTheme(dark: Boolean, content: @Composable () -> Unit) {
        val scheme = if (dark) darkColorScheme() else lightColorScheme()
        MaterialTheme(colorScheme = scheme) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .testTag(SCREENSHOT_ROOT_TAG)
                        .width(411.dp)
                        .height(900.dp)
                        .background(RajabUiTheme.pageBackground()),
                ) {
                    content()
                }
            }
        }
    }

    private fun rajabCoachScreenshot(
        baseName: String,
        dark: Boolean,
        afterIdle: AndroidComposeUiTest<ComponentActivity>.() -> Unit = {},
        content: @Composable () -> Unit,
    ) = runAndroidComposeUiTest<ComponentActivity> {
        activity!!.applyNightMode(dark)
        setContent { RajabCoachScreenshotTheme(dark = dark, content = content) }
        waitForIdle()
        mainClock.advanceTimeByFrame()
        waitForIdle()
        afterIdle()
        captureRajabPng(baseName, dark = dark)
    }

    @Composable
    private fun RamadanPrepRajabWorksPreview() {
        val rajab = demoRajabState()
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                stringResource(Res.string.ramadan_prep_title),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = RajabUiTheme.titleText(),
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            )
            RajabWorksSection(
                state = rajab,
                onOpenKhatma = {},
                onOpenAlBaqara = {},
                onOpenSalawat = {},
                onOpenAdhkar = {},
                onOpenSadaqah = {},
                onOpenSilatRahim = {},
                onOpenQiyam = {},
                onApplyRajabKhatmaGoal = {},
                showRajabKhatmaCta = true,
                onOpenMonthCertificate = {},
                onMonthCertificateLockedClick = {},
                monthCertificateUnlocked = true,
                monthCertificateHighlighted = false,
            )
            ShabanWorksSection(
                state = rajab,
                onOpenKhatma = {},
                onOpenAlBaqara = {},
                onOpenSalawat = {},
                onOpenAdhkar = {},
                onOpenSadaqah = {},
                onOpenSilatRahim = {},
                onOpenQiyam = {},
                onApplyShabanKhatmaGoal = {},
                showShabanKhatmaCta = false,
                onOpenMonthCertificate = {},
                onMonthCertificateLockedClick = {},
                monthCertificateUnlocked = true,
                monthCertificateHighlighted = false,
            )
        }
    }

    @Composable
    private fun ShabanWorksLockedPreview() {
        ShabanWorksSection(
            state = demoRajabState(shabanUnlocked = false),
            onOpenKhatma = {},
            onOpenAlBaqara = {},
            onOpenSalawat = {},
            onOpenAdhkar = {},
            onOpenSadaqah = {},
            onOpenSilatRahim = {},
            onOpenQiyam = {},
            onApplyShabanKhatmaGoal = {},
            showShabanKhatmaCta = false,
            onOpenMonthCertificate = {},
            onMonthCertificateLockedClick = {},
            monthCertificateUnlocked = false,
            monthCertificateHighlighted = false,
        )
    }

    private fun demoShabanWorksState(
        personalMonth: Long = 4_200,
        communityMonth: Long = 890_000,
    ): RajabWorksUiState =
        demoRajabState(shabanUnlocked = true).copy(
            showRajabSection = false,
            today = shabanToday,
            khatmaShabanPagesPreview = 6,
            khatmaGoalIsShabanEnd = false,
            communitySadaqaMonthTotal = communityMonth,
            sadaqaRajabCard = RajabSadaqaCardSnapshot(
                hijriMonthLabel = "شهر رجب",
                personalMonthTotal = 12_000,
                communityMonthTotal = 0,
            ),
            sadaqaShabanCard = RajabSadaqaCardSnapshot(
                hijriMonthLabel = "شهر شعبان",
                personalMonthTotal = personalMonth,
                communityMonthTotal = communityMonth,
            ),
        )

    @Composable
    private fun ShabanWorksUnlockedPreview() {
        val unlocked = demoShabanWorksState()
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            ShabanWorksSection(
                state = unlocked,
                onOpenKhatma = {},
                onOpenAlBaqara = {},
                onOpenSalawat = {},
                onOpenAdhkar = {},
                onOpenSadaqah = {},
                onOpenSilatRahim = {},
                onOpenQiyam = {},
                onApplyShabanKhatmaGoal = {},
                showShabanKhatmaCta = true,
                onOpenMonthCertificate = {},
                onMonthCertificateLockedClick = {},
                monthCertificateUnlocked = true,
                monthCertificateHighlighted = false,
            )
        }
    }

    @Test
    fun ramadanPrep_rajabWorksSection_light() =
        rajabScreenshot("ramadan-prep-rajab-works", dark = false, afterIdle = {
            onNodeWithText("أعمال رجب").assertIsDisplayed()
        }) { RamadanPrepRajabWorksPreview() }

    @Test
    fun ramadanPrep_rajabWorksSection_dark() =
        rajabScreenshot("ramadan-prep-rajab-works", dark = true) { RamadanPrepRajabWorksPreview() }

    @Composable
    private fun RajabWorksSectionPreview() {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            RajabWorksSection(
                state = demoRajabState(),
                onOpenKhatma = {},
                onOpenAlBaqara = {},
                onOpenSalawat = {},
                onOpenAdhkar = {},
                onOpenSadaqah = {},
                onOpenSilatRahim = {},
                onOpenQiyam = {},
                onApplyRajabKhatmaGoal = {},
                showRajabKhatmaCta = true,
                onOpenMonthCertificate = {},
                onMonthCertificateLockedClick = {},
                monthCertificateUnlocked = true,
                monthCertificateHighlighted = false,
            )
        }
    }

    @Test fun rajabWorksSection_light() = rajabScreenshot("rajab-works-section", dark = false, afterIdle = {
        onNodeWithTag(RajabWorksTags.workCard(RajabWirdId.Sadaqah)).performScrollTo()
        onNodeWithTag(RajabWorksTags.workCard(RajabWirdId.QiyamLayl)).performScrollTo()
        onNodeWithTag(RajabWorksTags.workCard(RajabWirdId.QiyamLayl)).assertIsDisplayed()
    }) { RajabWorksSectionPreview() }
    @Test fun rajabWorksSection_dark() = rajabScreenshot("rajab-works-section", dark = true, afterIdle = {
        onNodeWithTag(RajabWorksTags.workCard(RajabWirdId.QiyamLayl)).performScrollTo()
        onNodeWithTag(RajabWorksTags.workCard(RajabWirdId.QiyamLayl)).assertIsDisplayed()
    }) { RajabWorksSectionPreview() }

    @Composable
    private fun RajabWorksFinishersPreview() {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth(),
        ) {
            RajabWorksSection(
                state = demoRajabState(withFinishers = true),
                onOpenKhatma = {},
                onOpenAlBaqara = {},
                onOpenSalawat = {},
                onOpenAdhkar = {},
                onOpenSadaqah = {},
                onOpenSilatRahim = {},
                onOpenQiyam = {},
                onApplyRajabKhatmaGoal = {},
                showRajabKhatmaCta = true,
                onOpenMonthCertificate = {},
                onMonthCertificateLockedClick = {},
                monthCertificateUnlocked = true,
                monthCertificateHighlighted = false,
            )
        }
    }

    @Test
    fun rajabWorksFinishers_light() = rajabScreenshot("rajab-works-finishers", dark = false) { RajabWorksFinishersPreview() }

    @Test fun rajabWorksFinishers_dark() = rajabScreenshot("rajab-works-finishers", dark = true) { RajabWorksFinishersPreview() }

    @Test fun rajabWorksFinishers_empty_light() = rajabScreenshot("rajab-works-finishers-empty", dark = false) { RajabWorksSectionPreview() }

    @Test
    fun rajabWorksFinishers_adhkar_light() = rajabScreenshot(
        baseName = "rajab-works-finishers-adhkar",
        dark = false,
        afterIdle = {
            onNodeWithText("أتمّ أذكار الصباح اليوم", substring = true).assertIsDisplayed()
            onNodeWithText("أتمّ أذكار المساء اليوم", substring = true).assertIsDisplayed()
        },
    ) { RajabWorksFinishersPreview() }

    @Test
    fun rajabFinishersSheet_light() = rajabScreenshot("rajab-finishers-sheet", dark = false) {
        RajabFinishersSheetPreview()
    }

    @Test
    fun rajabFinishersSheet_dark() = rajabScreenshot("rajab-finishers-sheet", dark = true) {
        RajabFinishersSheetPreview()
    }

    @Test
    fun rajabSadaqaFinishersSheet_dark() = rajabScreenshot("rajab-sadaqa-finishers-codes", dark = true, afterIdle = {
        onNodeWithText("8B55B4", substring = true).assertIsDisplayed()
        onNodeWithText("فاطمة", substring = true).assertDoesNotExist()
    }) {
        RajabFinishersSheetPreviewPane(
            wirdId = RajabWirdId.Sadaqah,
            finishers = demoCommunityFinishers().forWird(RajabWirdId.Sadaqah),
        )
    }

    @Test
    fun rajabSadaqaFinishersSheet_light() = rajabScreenshot("rajab-sadaqa-finishers-codes", dark = false, afterIdle = {
        onNodeWithText("8B55B4", substring = true).assertIsDisplayed()
        onNodeWithText("فاطمة", substring = true).assertDoesNotExist()
    }) {
        RajabFinishersSheetPreviewPane(
            wirdId = RajabWirdId.Sadaqah,
            finishers = demoCommunityFinishers().forWird(RajabWirdId.Sadaqah),
        )
    }

    @Composable
    private fun RajabFinishersSheetPreview() {
        Column(
            modifier = Modifier
                .height(700.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            RajabFinishersSheetPreviewPane(
                wirdId = RajabWirdId.KhatmaWird,
                finishers = demoCommunityFinishers().forWird(RajabWirdId.KhatmaWird),
            )
        }
    }

    @Test
    fun shabanWorksSection_locked_light() =
        rajabScreenshot("shaban-works-section-locked", dark = false, afterIdle = {
            onNodeWithTag(RajabWorksTags.SHABAN_LOCKED).assertIsDisplayed()
        }) { ShabanWorksLockedPreview() }

    @Test
    fun shabanWorksSection_locked_dark() =
        rajabScreenshot("shaban-works-section-locked", dark = true) { ShabanWorksLockedPreview() }

    @Test
    fun shabanWorksSection_unlocked_light() =
        rajabScreenshot("shaban-works-section-unlocked", dark = false, afterIdle = {
            onNodeWithText("أعمال شعبان", substring = true).assertIsDisplayed()
            onNodeWithText("شهر شعبان", substring = true).assertIsDisplayed()
            onNodeWithText("شهر رجب", substring = true).assertDoesNotExist()
            onNodeWithTag(RajabWorksTags.workCard(RajabWirdId.Sadaqah)).performScrollTo()
            onNodeWithTag(RajabWorksTags.workCard(RajabWirdId.QiyamLayl)).performScrollTo()
        }) { ShabanWorksUnlockedPreview() }

    @Test fun shabanWorksSection_unlocked_dark() =
        rajabScreenshot("shaban-works-section-unlocked", dark = true, afterIdle = {
            onNodeWithTag(RajabWorksTags.workCard(RajabWirdId.QiyamLayl)).performScrollTo()
        }) { ShabanWorksUnlockedPreview() }

    @Composable
    private fun DailyWirdSalawatAttestedPreview() {
        val today = rajabToday
        DailyWirdCompletionCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.Salawat1000),
            title = rajabWirdTitle(RajabWirdId.Salawat1000, today),
            dateLine = formatRajabWirdDateLine(today),
            communityCount = 128,
            objectiveDone = true,
            attested = true,
            onAttest = {},
            onShare = {},
            hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.Salawat1000),
        )
    }

    @Test
    fun dailyWirdCard_salawat_attested_light() =
        rajabScreenshot("daily-wird-card-salawat-attested", dark = false, afterIdle = {
            onNodeWithTag(DailyWirdCardTags.DONE_BOX).assertIsDisplayed()
        }) { DailyWirdSalawatAttestedPreview() }

    @Test
    fun dailyWirdCard_salawat_attested_dark() =
        rajabScreenshot("daily-wird-card-salawat-attested", dark = true) { DailyWirdSalawatAttestedPreview() }

    @Composable
    private fun DailyWirdAlBaqaraPreview() {
        val today = rajabToday
        DailyWirdCompletionCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.AlBaqara),
            title = rajabWirdTitle(RajabWirdId.AlBaqara, today),
            dateLine = formatRajabWirdDateLine(today),
            communityCount = 52,
            objectiveDone = false,
            attested = false,
            onAttest = {},
            onShare = {},
            hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.AlBaqara),
        )
    }

    @Test
    fun dailyWirdCard_alBaqara_incomplete_light() =
        rajabScreenshot("daily-wird-card-albaqara", dark = false, afterIdle = {
            onNodeWithTag(DailyWirdCardTags.ATTEST_BUTTON).assertDoesNotExist()
        }) { DailyWirdAlBaqaraPreview() }

    @Test fun dailyWirdCard_alBaqara_ready_dark() = rajabScreenshot("daily-wird-card-albaqara", dark = true) { DailyWirdAlBaqaraPreview() }

    @Composable
    private fun DailyWirdLoadingPreview() {
        val today = rajabToday
        DailyWirdCompletionCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.KhatmaWird),
            title = rajabWirdTitle(RajabWirdId.KhatmaWird, today),
            dateLine = formatRajabWirdDateLine(today),
            communityCount = null,
            communityLoading = true,
            objectiveDone = false,
            attested = false,
            onAttest = {},
            onShare = {},
            hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.KhatmaWird),
        )
    }

    @Test fun dailyWirdCard_communityLoading_light() = rajabScreenshot("daily-wird-card-loading", dark = false) { DailyWirdLoadingPreview() }
    @Test fun dailyWirdCard_communityLoading_dark() = rajabScreenshot("daily-wird-card-loading", dark = true) { DailyWirdLoadingPreview() }

    @Composable
    private fun RajabKhatmaDetailPreview() {
        val state = demoRajabState()
        RajabDetailScreenshotColumn(
            title = stringResource(Res.string.rajab_khatma_title),
            card = {
                DailyWirdCompletionCard(
                    badgeLabel = rajabWirdBadgeLabel(RajabWirdId.KhatmaWird),
                    title = rajabWirdTitle(RajabWirdId.KhatmaWird, state.today),
                    dateLine = formatRajabWirdDateLine(state.today),
                    communityCount = state.communityCounts[RajabWirdId.KhatmaWird],
                    objectiveDone = state.khatmaWirdDone,
                    attested = false,
                    onAttest = {},
                    onShare = {},
                    hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.KhatmaWird),
                )
            },
            extra = {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        stringResource(Res.string.rajab_wird_open_challenge),
                        color = RajabUiTheme.accent(),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        stringResource(Res.string.khatma_continue_last),
                        color = RajabUiTheme.accent(),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(14.dp))
                RajabDetailProgressScreenshot(
                    label = stringResource(
                        Res.string.rajab_khatma_progress,
                        formatRajabKhatmaDailyProgress(state.khatmaTodayNew, state.khatmaWirdTarget),
                    ),
                    progress = state.khatmaTodayNew.toFloat() / state.khatmaWirdTarget,
                )
            },
        )
    }

    @Test
    fun rajabKhatmaDetail_light() = rajabScreenshot("rajab-detail-khatma", dark = false, afterIdle = {
        onNodeWithTag(DailyWirdCardTags.ATTEST_BUTTON).assertDoesNotExist()
        onNodeWithText("صفحة التحدي", substring = true).assertIsDisplayed()
        onNodeWithText("أكمل من آخر صفحة", substring = true).assertIsDisplayed()
    }) { RajabKhatmaDetailPreview() }
    @Test fun rajabKhatmaDetail_dark() = rajabScreenshot("rajab-detail-khatma", dark = true) { RajabKhatmaDetailPreview() }

    @Composable
    private fun RajabSalawatDetailPreview() {
        val state = demoRajabState()
        RajabDetailScreenshotColumn(
            title = stringResource(Res.string.rajab_salawat_title),
            card = {
                DailyWirdCompletionCard(
                    badgeLabel = rajabWirdBadgeLabel(RajabWirdId.Salawat1000),
                    title = rajabWirdTitle(RajabWirdId.Salawat1000, state.today),
                    dateLine = formatRajabWirdDateLine(state.today),
                    communityCount = state.communityCounts[RajabWirdId.Salawat1000],
                    objectiveDone = state.salawatDone,
                    attested = false,
                    onAttest = {},
                    onShare = {},
                    hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.Salawat1000),
                )
            },
            extra = {
                Spacer(Modifier.height(14.dp))
                RajabDetailProgressScreenshot(
                    label = stringResource(
                        Res.string.rajab_salawat_progress,
                        state.salawatToday.toArabicDigits(),
                        RAJAB_SALAWAT_DAILY_TARGET.toArabicDigits(),
                    ),
                    progress = state.salawatToday.toFloat() / RAJAB_SALAWAT_DAILY_TARGET,
                )
            },
        )
    }

    @Test fun rajabSalawatDetail_light() = rajabScreenshot("rajab-detail-salawat", dark = false) { RajabSalawatDetailPreview() }
    @Test fun rajabSalawatDetail_dark() = rajabScreenshot("rajab-detail-salawat", dark = true) { RajabSalawatDetailPreview() }

    @Composable
    private fun RajabAlBaqaraDetailPreview() {
        val state = demoRajabState()
        RajabDetailScreenshotColumn(
            title = stringResource(Res.string.rajab_albaqara_title),
            card = {
                DailyWirdCompletionCard(
                    badgeLabel = rajabWirdBadgeLabel(RajabWirdId.AlBaqara),
                    title = rajabWirdTitle(RajabWirdId.AlBaqara, state.today),
                    dateLine = formatRajabWirdDateLine(state.today),
                    communityCount = state.communityCounts[RajabWirdId.AlBaqara],
                    objectiveDone = state.alBaqaraDone,
                    attested = true,
                    onAttest = {},
                    onShare = {},
                    hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.AlBaqara),
                )
            },
        )
    }

    @Test fun rajabAlBaqaraDetail_light() = rajabScreenshot("rajab-detail-albaqara", dark = false) { RajabAlBaqaraDetailPreview() }
    @Test fun rajabAlBaqaraDetail_dark() = rajabScreenshot("rajab-detail-albaqara", dark = true) { RajabAlBaqaraDetailPreview() }

    @Composable
    private fun RajabDeedDetailPreview(attested: Boolean) {
        val state = if (attested) {
            demoRajabStateAttested(attestedWirdIds = setOf(RajabWirdId.Sadaqah))
        } else {
            demoRajabStateAttested(attestedWirdIds = emptySet())
        }
        val wirdId = RajabWirdId.Sadaqah
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            RowTopBar(title = stringResource(Res.string.rajab_deed_detail_title))
            TabRow(
                selectedTabIndex = 0,
                containerColor = RajabUiTheme.cardSurface(),
            ) {
                Tab(
                    selected = true,
                    onClick = {},
                    text = { Text(stringResource(Res.string.rajab_deed_tab_sadaqah)) },
                )
                Tab(
                    selected = false,
                    onClick = {},
                    text = { Text(stringResource(Res.string.rajab_deed_tab_silat_rahim)) },
                )
            }
            Column(
                Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DailyWirdCompletionCard(
                    badgeLabel = rajabWirdBadgeLabel(wirdId),
                    title = rajabWirdTitle(wirdId, state.today),
                    dateLine = formatRajabWirdDateLine(state.today),
                    communityCount = state.communityCounts[wirdId],
                    objectiveDone = attested,
                    attested = attested,
                    onAttest = {},
                    onShare = {},
                    hexBandLabel = rajabWirdHexBandLabel(wirdId),
                )
                RajabSadaqaTotalsPanel(
                    communityToday = state.communitySadaqaTodayTotal,
                    communityMonth = state.sadaqaCardFor(RajabPrepMonth.Rajab).communityMonthTotal,
                    yoursToday = state.sadaqaDailyTotal,
                    yoursMonth = state.sadaqaCardFor(RajabPrepMonth.Rajab).personalMonthTotal,
                    hijriMonthLabel = state.sadaqaCardFor(RajabPrepMonth.Rajab).hijriMonthLabel,
                )
                OutlinedTextField(
                    value = "٥٠٠".toArabicIndicDigits(),
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(Res.string.rajab_sadaqa_amount_hint)) },
                    enabled = false,
                )
                if (!attested) {
                    OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Text(
                            stringResource(Res.string.rajab_deed_attest_cta),
                            color = RajabUiTheme.accent(),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }

    @Test
    fun rajabDeedDetail_pending_light() =
        rajabScreenshot("rajab-detail-deed-pending", dark = false, afterIdle = {
            onNodeWithText("أتممت هذا العمل اليوم").assertIsDisplayed()
        }) { RajabDeedDetailPreview(attested = false) }

    @Test fun rajabDeedDetail_pending_dark() =
        rajabScreenshot("rajab-detail-deed-pending", dark = true) { RajabDeedDetailPreview(attested = false) }

    @Test
    fun rajabDeedDetail_attested_light() =
        rajabScreenshot("rajab-detail-deed-attested", dark = false, afterIdle = {
            onNodeWithTag(DailyWirdCardTags.DONE_BOX).assertIsDisplayed()
            onNodeWithText("أتممت هذا العمل اليوم").assertDoesNotExist()
        }) { RajabDeedDetailPreview(attested = true) }

    @Test fun rajabDeedDetail_attested_dark() =
        rajabScreenshot("rajab-detail-deed-attested", dark = true) { RajabDeedDetailPreview(attested = true) }

    @Test
    fun rajabSadaqaAmounts_light() = rajabScreenshot("rajab-sadaqa-amounts", dark = false, afterIdle = {
        onNodeWithText("صدقات المحبين", substring = true).assertIsDisplayed()
        onNodeWithText("شهر رجب", substring = true).assertIsDisplayed()
        onNodeWithText("مبلغ الصدقة", substring = true).assertIsDisplayed()
    }) {
        RajabDeedDetailPreview(attested = false)
    }

    @Test
    fun rajabSadaqaAmounts_dark() = rajabScreenshot("rajab-sadaqa-amounts", dark = true) {
        RajabDeedDetailPreview(attested = false)
    }

    @Composable
    private fun RajabQiyamDetailPreview(attested: Boolean) {
        val state = demoRajabStateAttested(
            attestedWirdIds = if (attested) setOf(RajabWirdId.QiyamLayl) else emptySet(),
            withFinishers = true,
        )
        val wirdId = RajabWirdId.QiyamLayl
        RajabDetailScreenshotColumn(
            title = stringResource(Res.string.rajab_qiyam_screen_title),
            card = {
                Text(stringResource(Res.string.rajab_qiyam_hadith))
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(Res.string.rajab_qiyam_hadith_sanad),
                    color = RajabUiTheme.mutedText(),
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(12.dp))
                DailyWirdCompletionCard(
                    badgeLabel = rajabWirdBadgeLabel(wirdId),
                    title = rajabWirdTitle(wirdId, state.today),
                    dateLine = formatRajabWirdDateLine(state.today),
                    communityCount = state.communityCounts[wirdId],
                    objectiveDone = attested,
                    attested = attested,
                    onAttest = {},
                    onShare = {},
                    hexBandLabel = rajabWirdHexBandLabel(wirdId),
                )
            },
            extra = {
                if (!attested) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Text(
                            stringResource(Res.string.rajab_qiyam_attest_cta),
                            color = RajabUiTheme.accent(),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
    }

    @Test
    fun rajabQiyamCompletion_light() = rajabScreenshot("rajab-qiyam-completion", dark = false, afterIdle = {
        onNodeWithText("صليتُ قيام الليل اليوم", substring = true).assertIsDisplayed()
        onNodeWithText("أفضلُ الصلاةِ بعد الفريضةِ", substring = true).assertIsDisplayed()
        onNodeWithText("رواه مسلم", substring = true).assertIsDisplayed()
    }) { RajabQiyamDetailPreview(attested = false) }

    @Test
    fun rajabQiyamCompletion_dark() = rajabScreenshot("rajab-qiyam-completion", dark = true) {
        RajabQiyamDetailPreview(attested = false)
    }

    @Composable
    private fun RajabSadaqaFinishersInContextPreview() {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RajabWorksSection(
                state = demoRajabState(withFinishers = true),
                onOpenKhatma = {},
                onOpenAlBaqara = {},
                onOpenSalawat = {},
                onOpenAdhkar = {},
                onOpenSadaqah = {},
                onOpenSilatRahim = {},
                onOpenQiyam = {},
                onApplyRajabKhatmaGoal = {},
                showRajabKhatmaCta = true,
                onOpenMonthCertificate = {},
                onMonthCertificateLockedClick = {},
                monthCertificateUnlocked = true,
                monthCertificateHighlighted = false,
            )
            RajabFinishersSheetPreviewPane(
                wirdId = RajabWirdId.Sadaqah,
                finishers = demoCommunityFinishers().forWird(RajabWirdId.Sadaqah),
            )
        }
    }

    @Test
    fun rajabSadaqaFinishersInContext_dark() = rajabScreenshot(
        baseName = "rajab-sadaqa-finishers-in-context",
        dark = true,
        afterIdle = {
            onNodeWithTag(RajabFinishersTags.SHEET).performScrollTo()
            onNodeWithTag(RajabFinishersTags.SHEET).assertIsDisplayed()
        },
    ) {
        RajabSadaqaFinishersInContextPreview()
    }

    @Composable
    private fun AdhkarScreenPreview(period: RajabAdhkarPeriod) {
        val today = rajabToday
        val wirdId = if (period == RajabAdhkarPeriod.Morning) RajabWirdId.AdhkarMorning else RajabWirdId.AdhkarEvening
        val items = RajabAdhkarCatalog.forPeriod(period)
        val demoCounts = mapOf(
            items[0].id to items[0].targetCount,
            items[1].id to 1,
            items[2].id to 0,
        )
        Column(
            Modifier.testTag("rajab_adhkar_screen"),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            RowTopBar(title = stringResource(Res.string.rajab_adhkar_screen_title))
            TabRow(
                selectedTabIndex = if (period == RajabAdhkarPeriod.Morning) 0 else 1,
                containerColor = RajabUiTheme.cardSurface(),
            ) {
                Tab(
                    selected = period == RajabAdhkarPeriod.Morning,
                    onClick = {},
                    text = { Text(stringResource(Res.string.rajab_adhkar_tab_morning)) },
                )
                Tab(
                    selected = period == RajabAdhkarPeriod.Evening,
                    onClick = {},
                    text = { Text(stringResource(Res.string.rajab_adhkar_tab_evening)) },
                )
            }
            Column(
                Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DailyWirdCompletionCard(
                    badgeLabel = rajabWirdBadgeLabel(wirdId),
                    title = rajabWirdTitle(wirdId, today),
                    dateLine = formatRajabWirdDateLine(today),
                    communityCount = 84,
                    objectiveDone = false,
                    attested = false,
                    onAttest = {},
                    onShare = {},
                    hexBandLabel = rajabWirdHexBandLabel(wirdId),
                )
                items.take(3).forEach { item ->
                    RajabAdhkarDhikrCard(
                        item = item,
                        count = demoCounts[item.id] ?: 0,
                        onTap = {},
                    )
                }
            }
        }
    }

    @Test
    fun adhkarMorningScreen_light() =
        rajabScreenshot("rajab-adhkar-morning", dark = false, afterIdle = {
            onNodeWithText("قُلْ هُوَ اللَّهُ أَحَدٌ", substring = true).assertIsDisplayed()
            onNodeWithText("ورد أذكار الصباح", substring = true).assertIsDisplayed()
            onNodeWithText("آية الكرسي", substring = true).assertIsDisplayed()
        }) { AdhkarScreenPreview(RajabAdhkarPeriod.Morning) }

    @Test fun adhkarMorningScreen_dark() = rajabScreenshot("rajab-adhkar-morning", dark = true) { AdhkarScreenPreview(RajabAdhkarPeriod.Morning) }

    @Test
    fun adhkarEveningScreen_light() =
        rajabScreenshot("rajab-adhkar-evening", dark = false, afterIdle = {
            onNodeWithText("ورد أذكار المساء", substring = true).assertIsDisplayed()
        }) { AdhkarScreenPreview(RajabAdhkarPeriod.Evening) }

    @Test fun adhkarEveningScreen_dark() = rajabScreenshot("rajab-adhkar-evening", dark = true) { AdhkarScreenPreview(RajabAdhkarPeriod.Evening) }

    @Composable
    private fun RowTopBar(title: String) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            IconButton(onClick = {}) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = RajabUiTheme.titleText())
            }
            Text(title, fontWeight = FontWeight.Bold, color = RajabUiTheme.titleText(), modifier = Modifier.weight(1f))
        }
    }

    @Composable
    private fun RajabDetailScreenshotColumn(
        title: String,
        card: @Composable () -> Unit,
        extra: @Composable () -> Unit = {},
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            RowTopBar(title)
            card()
            extra()
        }
    }

    @Composable
    private fun DailyWirdShareArabicNamePreview() {
        val today = rajabToday
        DailyWirdShareCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.Salawat1000),
            title = rajabWirdTitle(RajabWirdId.Salawat1000, today),
            dateLine = formatRajabWirdDateLine(today),
            hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.Salawat1000),
            attested = true,
            sharerDisplayName = "محمود مبارك",
        )
    }

    @Composable
    private fun DailyWirdShareLongLatinNamePreview() {
        val today = rajabToday
        DailyWirdShareCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.Salawat1000),
            title = rajabWirdTitle(RajabWirdId.Salawat1000, today),
            dateLine = formatRajabWirdDateLine(today),
            hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.Salawat1000),
            attested = true,
            sharerDisplayName = "Christopher Alexander Montgomery",
        )
    }

    @Test
    fun dailyWirdShareCard_arabicName_light() =
        rajabScreenshot("daily-wird-share-arabic-name", dark = false, afterIdle = {
            onNodeWithTag(DailyWirdShareCardTags.SHARER_LINE).assertIsDisplayed()
        }) { DailyWirdShareArabicNamePreview() }

    @Test
    fun dailyWirdShareCard_arabicName_dark() =
        rajabScreenshot("daily-wird-share-arabic-name", dark = true) { DailyWirdShareArabicNamePreview() }

    @Test
    fun dailyWirdShareCard_longLatinName_light() =
        rajabScreenshot("daily-wird-share-latin-name", dark = false, afterIdle = {
            onNodeWithTag(DailyWirdShareCardTags.SHARER_LINE).assertIsDisplayed()
        }) { DailyWirdShareLongLatinNamePreview() }

    @Test
    fun dailyWirdShareCard_longLatinName_dark() =
        rajabScreenshot("daily-wird-share-latin-name", dark = true) { DailyWirdShareLongLatinNamePreview() }

    @Test
    fun rajabCoach_stepEntry_light() =
        rajabCoachScreenshot("rajab-coach-entry", dark = false, afterIdle = {
            onNodeWithTag(RajabWorksCoachTags.OVERLAY).assertIsDisplayed()
            onNodeWithTag(RajabWorksCoachTags.ENTRY_CARD).assertIsDisplayed()
        }) { RajabCoachEntryStepPreview() }

    @Test
    fun rajabCoach_stepEntry_dark() =
        rajabCoachScreenshot("rajab-coach-entry", dark = true) { RajabCoachEntryStepPreview() }

    @Test
    fun rajabCoach_stepRajabWorks_light() =
        rajabCoachScreenshot("rajab-coach-works", dark = false, afterIdle = {
            onNodeWithTag(RajabWorksCoachTags.OVERLAY).assertIsDisplayed()
            onNodeWithTag(RajabWorksTags.SECTION).assertIsDisplayed()
        }) { RajabCoachWorksStepPreview() }

    @Test
    fun rajabCoach_stepRajabWorks_dark() =
        rajabCoachScreenshot("rajab-coach-works", dark = true) { RajabCoachWorksStepPreview() }

    @Composable
    private fun RajabCoachEntryStepPreview() {
        val (prepTarget, prepModifier) = rememberCoachMarkTarget(true)
        Box(Modifier.fillMaxSize().background(RajabUiTheme.pageBackground())) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(Res.string.challenges_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = RajabUiTheme.titleText(),
                )
                RamadanChallengesEntryCard(
                    sectionPhase = RamadanSectionPhase.Hidden,
                    onOpenDiary = {},
                    onOpenPrep = {},
                    teaserDaysUntil = 12,
                    modifier = prepModifier,
                )
            }
            RajabWorksCoachLayer(
                phase = RajabWorksCoachPhase.HighlightPrepEntry,
                stepIndex = 1,
                targetBounds = prepTarget.boundsInRoot,
                onNext = {},
                onDone = {},
                onSkip = {},
            )
        }
    }

    @Composable
    private fun RajabCoachWorksStepPreview() {
        val (sectionTarget, sectionModifier) = rememberCoachMarkTarget(true)
        Box(Modifier.fillMaxSize().background(RajabUiTheme.pageBackground())) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "الاستعداد لرمضان وأعمال رجب وشعبان",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = RajabUiTheme.titleText(),
                )
                RajabWorksSection(
                    state = demoRajabState(),
                    onOpenKhatma = {},
                    onOpenAlBaqara = {},
                    onOpenSalawat = {},
                    onOpenAdhkar = {},
                    onOpenSadaqah = {},
                    onOpenSilatRahim = {},
                    onOpenQiyam = {},
                    onApplyRajabKhatmaGoal = {},
                    showRajabKhatmaCta = true,
                onOpenMonthCertificate = {},
                onMonthCertificateLockedClick = {},
                monthCertificateUnlocked = true,
                monthCertificateHighlighted = false,
                    modifier = sectionModifier,
                )
            }
            RajabWorksCoachLayer(
                phase = RajabWorksCoachPhase.HighlightRajabSection,
                stepIndex = 2,
                targetBounds = sectionTarget.boundsInRoot,
                onNext = {},
                onDone = {},
                onSkip = {},
            )
        }
    }

    @Composable
    private fun RajabCoachTabStepPreview() {
        val (challengesTabTarget, challengesTabModifier) = rememberCoachMarkTarget(true)
        Box(
            Modifier
                .fillMaxSize()
                .background(MohamedLoversPalette.DeepBlue),
        ) {
            Column(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Text(
                        text = stringResource(Res.string.bottom_nav_mohamed_lovers),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MohamedLoversPalette.GoldHighlight,
                    )
                }
                NavigationBar(
                    containerColor = Color(0xFF0A1528),
                    tonalElevation = 0.dp,
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = {},
                        icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                        label = { Text(stringResource(Res.string.bottom_nav_mohamed_lovers)) },
                        colors = coachNavColors(),
                    )
                    NavigationBarItem(
                        modifier = challengesTabModifier.testTag(RajabWorksCoachTags.CHALLENGES_TAB),
                        selected = false,
                        onClick = {},
                        icon = { Icon(Icons.Default.Spa, contentDescription = null) },
                        label = { Text(stringResource(Res.string.bottom_nav_challenges)) },
                        colors = coachNavColors(),
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null) },
                        label = { Text(stringResource(Res.string.bottom_nav_achievements)) },
                        colors = coachNavColors(),
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = { Icon(Icons.Default.AutoStories, contentDescription = null) },
                        label = { Text(stringResource(Res.string.bottom_nav_articles)) },
                        colors = coachNavColors(),
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text(stringResource(Res.string.bottom_nav_settings)) },
                        colors = coachNavColors(),
                    )
                }
            }
            RajabWorksCoachLayer(
                phase = RajabWorksCoachPhase.HighlightChallengesTab,
                stepIndex = 0,
                targetBounds = challengesTabTarget.boundsInRoot,
                onNext = {},
                onDone = {},
                onSkip = {},
            )
        }
    }

    @Composable
    private fun coachNavColors() = NavigationBarItemDefaults.colors(
        selectedIconColor = MohamedLoversPalette.GoldHighlight,
        selectedTextColor = MohamedLoversPalette.GoldHighlight,
        indicatorColor = MohamedLoversPalette.GoldBase.copy(alpha = 0.16f),
        unselectedIconColor = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
        unselectedTextColor = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
    )

    @Composable
    private fun RajabWirdRewardPreview() {
        val today = rajabToday
        RajabWirdCompletionRewardScreen(
            wirdId = RajabWirdId.Salawat1000,
            today = today,
            communityCount = 128,
            communityLoading = false,
            onCelebrationAcknowledged = {},
            onDismiss = {},
            onShare = {},
            sharerDisplayName = "محمود مبارك",
        )
    }

    @Test
    fun rajabCoach_stepTab_light() =
        rajabCoachScreenshot("rajab-coach-tab", dark = false, afterIdle = {
            onNodeWithTag(RajabWorksCoachTags.OVERLAY).assertIsDisplayed()
            onNodeWithTag(RajabWorksCoachTags.CHALLENGES_TAB).assertIsDisplayed()
        }) { RajabCoachTabStepPreview() }

    @Test fun rajabCoach_stepTab_dark() =
        rajabCoachScreenshot("rajab-coach-tab", dark = true) { RajabCoachTabStepPreview() }

    @Test
    fun rajabWirdReward_light() =
        rajabScreenshot("rajab-wird-reward", dark = false, afterIdle = {
            onNodeWithTag(RajabWirdRewardTags.SCREEN).assertIsDisplayed()
            onNodeWithTag(DailyWirdCardTags.DONE_BOX).assertIsDisplayed()
        }) { RajabWirdRewardPreview() }

    @Test fun rajabWirdReward_dark() = rajabScreenshot("rajab-wird-reward", dark = true) { RajabWirdRewardPreview() }

    private fun demoMonthCertificateSnapshot(withSadaqa: Boolean): RajabPrepMonthStatsSnapshot =
        RajabPrepMonthStatsSnapshot(
            hijriMonthKey = "1448-07",
            hijriYear = 1448,
            hijriMonth = HIJRI_MONTH_RAJAB,
            monthDays = 30,
            perWird = listOf(
                RajabWirdMonthLineStats(RajabWirdId.KhatmaWird, 12, 4, distinctMushafPages = 45),
                RajabWirdMonthLineStats(RajabWirdId.AlBaqara, 9, 3),
                RajabWirdMonthLineStats(RajabWirdId.Salawat1000, 15, 5),
                RajabWirdMonthLineStats(RajabWirdId.AdhkarMorning, 11, 2),
                RajabWirdMonthLineStats(RajabWirdId.AdhkarEvening, 7, 2),
                RajabWirdMonthLineStats(RajabWirdId.QiyamLayl, 8, 3),
                RajabWirdMonthLineStats(RajabWirdId.Sadaqah, 6, 2),
                RajabWirdMonthLineStats(RajabWirdId.SilatRahim, 5, 2),
            ),
            daysActive = 20,
            longestStreakOverall = 7,
            sadaqaMonthlyTotal = if (withSadaqa) 1_500L else 0L,
        )

    @Composable
    private fun RajabMonthCertificateCardPreview(withSadaqa: Boolean, showSadaqaTotal: Boolean = withSadaqa) {
        RajabMonthCertificateCard(
            snapshot = demoMonthCertificateSnapshot(withSadaqa),
            sharerDisplayName = "محمود",
            showSadaqaTotal = showSadaqaTotal,
        )
    }

    @Composable
    private fun RajabMonthCertificateRajabSectionPreview() {
        RajabWorksSection(
            state = demoRajabState(),
            onOpenKhatma = {},
            onOpenAlBaqara = {},
            onOpenSalawat = {},
            onOpenAdhkar = {},
            onOpenSadaqah = {},
            onOpenSilatRahim = {},
            onOpenQiyam = {},
            onApplyRajabKhatmaGoal = {},
            showRajabKhatmaCta = true,
            onOpenMonthCertificate = {},
            onMonthCertificateLockedClick = {},
            monthCertificateUnlocked = true,
            monthCertificateHighlighted = true,
        )
    }

    @Composable
    private fun ShabanDualCertificateEntriesPreview() {
        val state = demoShabanWorksState()
        Column(
            modifier = Modifier.testTag(RajabMonthCertificateEntryTags.SHABAN_ENTRIES_BLOCK),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RajabMonthCertificateEntryButton(
                highlighted = true,
                locked = false,
                pastRajabLabel = true,
                onClick = {},
                onLockedClick = {},
            )
            ShabanWorksSection(
                state = state,
                onOpenKhatma = {},
                onOpenAlBaqara = {},
                onOpenSalawat = {},
                onOpenAdhkar = {},
                onOpenSadaqah = {},
                onOpenSilatRahim = {},
                onOpenQiyam = {},
                onApplyShabanKhatmaGoal = {},
                showShabanKhatmaCta = true,
                onOpenMonthCertificate = {},
                onMonthCertificateLockedClick = {},
                monthCertificateUnlocked = false,
                monthCertificateHighlighted = false,
            )
        }
    }

    @Test
    fun rajabMonthCertificate_withSadaqa_dark() =
        rajabScreenshot(
            baseName = "rajab-month-certificate-with-sadaqa",
            dark = true,
            cropTag = RajabMonthCertificateCardTags.CARD,
            maxHeightPx = 3_600,
            afterIdle = {
                onNodeWithTag(RajabMonthCertificateCardTags.SADAQA_LINE).assertExists()
                onNodeWithTag(RajabMonthCertificateCardTags.CLOSING_LINE).assertExists()
                onNodeWithTag(RajabMonthCertificateCardTags.FOOTER_LINE).assertExists()
                onNodeWithText(formatLongArabicIndicGrouped(1_500L)).assertIsDisplayed()
                onNodeWithText("قيام الليل", substring = true).assertIsDisplayed()
                onNodeWithText("صلة الرحم", substring = true).assertIsDisplayed()
            },
        ) {
            RajabMonthCertificateCardPreview(withSadaqa = true)
        }

    @Test
    fun rajabMonthCertificate_shareCapture_withSadaqa_showsFullCard() =
        runAndroidComposeUiTest<ComponentActivity> {
            activity!!.applyNightMode(true)
            setContent {
                RajabScreenshotTheme(dark = true) {
                    RajabMonthCertificateShareCaptureSurface(
                        snapshot = demoMonthCertificateSnapshot(withSadaqa = true),
                        sharerDisplayName = "محمود",
                        showSadaqaTotal = true,
                        graphicsLayer = rememberGraphicsLayer(),
                        visibleForScreenshot = true,
                    )
                }
            }
            waitForIdle()
            ensureWindowFitsTag(RajabMonthCertificateCardTags.SHARE_CAPTURE_ROOT)
            waitForIdle()
            onNodeWithTag(RajabMonthCertificateCardTags.SHARE_CAPTURE_ROOT).assertExists()
            onNodeWithTag(RajabMonthCertificateCardTags.SADAQA_LINE).assertExists()
            onNodeWithTag(RajabMonthCertificateCardTags.CLOSING_LINE).assertExists()
            onNodeWithTag(RajabMonthCertificateCardTags.FOOTER_LINE).assertExists()
        }

    @Test
    fun rajabMonthCertificate_entry_inRajabSection_dark() =
        rajabScreenshot(
            baseName = "rajab-month-certificate-entry-highlight",
            dark = true,
            cropTag = RajabWorksTags.SECTION,
            afterIdle = {
                onNodeWithTag(RajabMonthCertificateEntryTags.BUTTON).assertIsDisplayed()
            },
        ) {
            RajabMonthCertificateRajabSectionPreview()
        }

    @Test
    fun rajabMonthCertificate_shabanDualEntries_dark() =
        rajabScreenshot(
            baseName = "rajab-month-certificate-shaban-entries",
            dark = true,
            cropTag = RajabMonthCertificateEntryTags.SHABAN_ENTRIES_BLOCK,
            maxHeightPx = 2_800,
            afterIdle = {
                onNodeWithTag(RajabMonthCertificateEntryTags.PAST_RAJAB_BUTTON).assertIsDisplayed()
                onNodeWithTag(RajabMonthCertificateEntryTags.BUTTON_LOCKED).assertIsDisplayed()
                onNodeWithText("شهادة شهر رجب").assertIsDisplayed()
                onNodeWithText("شهادة الشهر").assertIsDisplayed()
            },
        ) {
            ShabanDualCertificateEntriesPreview()
        }

    @Composable
    private fun PrCertificateShabanSectionCertLockedPreview() {
        Box(
            Modifier
                .fillMaxSize()
                .background(RajabUiTheme.pageBackground()),
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ShabanWorksSection(
                    state = demoShabanWorksState(),
                    onOpenKhatma = {},
                    onOpenAlBaqara = {},
                    onOpenSalawat = {},
                    onOpenAdhkar = {},
                    onOpenSadaqah = {},
                    onOpenSilatRahim = {},
                    onOpenQiyam = {},
                    onApplyShabanKhatmaGoal = {},
                    showShabanKhatmaCta = true,
                    onOpenMonthCertificate = {},
                    onMonthCertificateLockedClick = {},
                    monthCertificateUnlocked = false,
                    monthCertificateHighlighted = false,
                )
            }
        }
    }

    @Composable
    private fun PrCertificateFullScreenPreview(showSadaqaTotal: Boolean) {
        RajabMonthCertificateScreen(
            snapshot = demoMonthCertificateSnapshot(withSadaqa = true),
            sharerDisplayName = "محمود",
            showSadaqaTotal = showSadaqaTotal,
            onShowSadaqaTotalChange = {},
            onDismiss = {},
            onShare = {},
        )
    }

    @Test
    fun prCertificate_shabanLockedDuringRajab_dark() =
        rajabScreenshot(
            baseName = "shaban-certificate-button-locked-during-rajab",
            dark = true,
            cropTag = RajabWorksTags.SHABAN_SECTION,
            maxHeightPx = 2_800,
            afterIdle = {
                onNodeWithTag(RajabMonthCertificateEntryTags.BUTTON_LOCKED).assertIsDisplayed()
                onNodeWithTag(RajabWorksTags.MONTH_CERTIFICATE_LOCKED_HINT).assertIsDisplayed()
            },
        ) {
            PrCertificateShabanSectionCertLockedPreview()
        }

    @Test
    fun prCertificate_cardSadaqaOn_dark() =
        rajabScreenshot(
            baseName = "rajab-month-certificate-card-sadaqa-on",
            dark = true,
            cropTag = RajabMonthCertificateCardTags.CARD,
            maxHeightPx = 3_600,
            afterIdle = {
                onNodeWithTag(RajabMonthCertificateCardTags.SADAQA_LINE).assertExists()
            },
        ) {
            RajabMonthCertificateCardPreview(withSadaqa = true, showSadaqaTotal = true)
        }

    @Test
    fun prCertificate_cardSadaqaOff_dark() =
        rajabScreenshot(
            baseName = "rajab-month-certificate-card-sadaqa-off",
            dark = true,
            cropTag = RajabMonthCertificateCardTags.CARD,
            maxHeightPx = 3_600,
            afterIdle = {
                onNodeWithTag(RajabMonthCertificateCardTags.SADAQA_LINE).assertDoesNotExist()
            },
        ) {
            RajabMonthCertificateCardPreview(withSadaqa = true, showSadaqaTotal = false)
        }

    @Test
    fun prCertificate_screenSadaqaSwitchOn_dark() =
        rajabScreenshot(
            baseName = "rajab-month-certificate-screen-sadaqa-on",
            dark = true,
            cropTag = RajabMonthCertificateTags.SCREEN,
            maxHeightPx = 4_000,
            afterIdle = {
                onNodeWithTag(RajabMonthCertificateTags.SHOW_SADAQA_SWITCH).performScrollTo()
                waitForIdle()
                ensureWindowFitsTag(RajabMonthCertificateTags.SCREEN)
                waitForIdle()
                onNodeWithTag(RajabMonthCertificateTags.SHOW_SADAQA_SWITCH).assertIsDisplayed()
                onNodeWithTag(RajabMonthCertificateCardTags.SADAQA_LINE).assertExists()
            },
        ) {
            PrCertificateFullScreenPreview(showSadaqaTotal = true)
        }

    @Test
    fun prCertificate_screenSadaqaSwitchOff_dark() =
        rajabScreenshot(
            baseName = "rajab-month-certificate-screen-sadaqa-off",
            dark = true,
            cropTag = RajabMonthCertificateTags.SCREEN,
            maxHeightPx = 4_000,
            afterIdle = {
                onNodeWithTag(RajabMonthCertificateTags.SHOW_SADAQA_SWITCH).performScrollTo()
                waitForIdle()
                ensureWindowFitsTag(RajabMonthCertificateTags.SCREEN)
                waitForIdle()
                onNodeWithTag(RajabMonthCertificateTags.SHOW_SADAQA_SWITCH).assertIsDisplayed()
                onNodeWithTag(RajabMonthCertificateCardTags.SADAQA_LINE).assertDoesNotExist()
            },
        ) {
            PrCertificateFullScreenPreview(showSadaqaTotal = false)
        }

    @Test
    fun prCertificate_shareCapture_sadaqaOff_hidesTotal() =
        runAndroidComposeUiTest<ComponentActivity> {
            activity!!.applyNightMode(true)
            val shareBitmapDeferred = CompletableDeferred<ImageBitmap?>()
            setContent {
                val graphicsLayer = rememberGraphicsLayer()
                val shareBackdrop = Color(0xFF0E1614)
                MaterialTheme(colorScheme = darkColorScheme()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(shareBackdrop),
                            contentAlignment = Alignment.TopStart,
                        ) {
                            RajabMonthCertificateShareCaptureSurface(
                                snapshot = demoMonthCertificateSnapshot(withSadaqa = true),
                                sharerDisplayName = "محمود",
                                showSadaqaTotal = false,
                                graphicsLayer = graphicsLayer,
                                visibleForScreenshot = true,
                            )
                        }
                        LaunchedEffect(graphicsLayer) {
                            withFrameMillis { }
                            withFrameMillis { }
                            withFrameMillis { }
                            val exported =
                                runCatching { graphicsLayer.toImageBitmap() }
                                    .getOrNull()
                                    ?.takeIf { it.asAndroidBitmap().width > 0 }
                            shareBitmapDeferred.complete(exported)
                        }
                    }
                }
            }
            waitForIdle()
            for (i in 0 until 12) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
                if (shareBitmapDeferred.isCompleted) break
            }
            if (!shareBitmapDeferred.isCompleted) {
                shareBitmapDeferred.complete(null)
            }
            onNodeWithTag(RajabMonthCertificateCardTags.SADAQA_LINE).assertDoesNotExist()
            onNodeWithTag(RajabMonthCertificateCardTags.CLOSING_LINE).assertExists()
            onNodeWithTag(RajabMonthCertificateCardTags.FOOTER_LINE).assertExists()
            val rootBounds =
                onNodeWithTag(RajabMonthCertificateCardTags.SHARE_CAPTURE_ROOT)
                    .getUnclippedBoundsInRoot()
            val activity = checkNotNull(activity)
            val density = activity.resources.displayMetrics.density
            val neededWidthPx =
                ((rootBounds.right - rootBounds.left).value * density).roundToInt().coerceAtLeast(1)
            val neededHeightPx =
                ((rootBounds.bottom - rootBounds.top).value * density).roundToInt().coerceAtLeast(1)
            activity.window.setLayout(neededWidthPx, neededHeightPx)
            val decor = activity.window.decorView
            decor.measure(
                MeasureSpec.makeMeasureSpec(neededWidthPx, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(neededHeightPx, MeasureSpec.EXACTLY),
            )
            decor.layout(0, 0, neededWidthPx, neededHeightPx)
            waitForIdle()
            val imageBitmap = runBlocking { withTimeout(8_000) { shareBitmapDeferred.await() } }
            val bitmap =
                imageBitmap?.takeIf { it.asAndroidBitmap().width > 0 }?.asAndroidBitmap()
                    ?: run {
                        val full = Bitmap.createBitmap(neededWidthPx, neededHeightPx, Bitmap.Config.ARGB_8888)
                        decor.draw(Canvas(full))
                        full
                    }
            val expectedWidthPx =
                (RajabMonthCertificateShareBitmapWidth.value * density).roundToInt()
            assertTrue(
                "Share bitmap width ${bitmap.width}px, expected $expectedWidthPx px",
                kotlin.math.abs(bitmap.width - expectedWidthPx) <= 14,
            )
            assertRajabShareBitmapSymmetricMargins(bitmap, backdropArgb = 0xFF0E1614.toInt())
            val out = File(
                PrMediaScreenshotPaths.outputDir(),
                screenshotFileName("rajab-month-certificate-share-sadaqa-off", dark = true),
            )
            out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            assertTrue("PNG too small: ${out.absolutePath}", out.length() > 4_000)
        }

    private fun assertRajabShareBitmapSymmetricMargins(bitmap: Bitmap, backdropArgb: Int) {
        val yBand = (bitmap.height * 0.35).toInt()..(bitmap.height * 0.55).toInt()
        fun columnMostlyBackdrop(x: Int): Boolean {
            var backdropSamples = 0
            var total = 0
            for (y in yBand) {
                if (y !in 0 until bitmap.height) continue
                total++
                if (colorNearArgb(bitmap.getPixel(x, y), backdropArgb, threshold = 40)) {
                    backdropSamples++
                }
            }
            return total > 0 && backdropSamples * 100 / total >= 85
        }
        var leftMargin = 0
        while (leftMargin < bitmap.width && columnMostlyBackdrop(leftMargin)) {
            leftMargin++
        }
        var rightMargin = 0
        var x = bitmap.width - 1
        while (x >= 0 && columnMostlyBackdrop(x)) {
            rightMargin++
            x--
        }
        assertTrue(
            "Left margin ${leftMargin}px should equal right margin ${rightMargin}px (bitmap ${bitmap.width}×${bitmap.height})",
            leftMargin == rightMargin,
        )
        val expectedMarginPx =
            (
                bitmap.width * RajabMonthCertificateShareBitmapPadding.value /
                    RajabMonthCertificateShareBitmapWidth.value
                ).roundToInt()
        assertTrue(
            "Expected ~$expectedMarginPx px margin, got left=$leftMargin right=$rightMargin",
            kotlin.math.abs(leftMargin - expectedMarginPx) <= 3 &&
                kotlin.math.abs(rightMargin - expectedMarginPx) <= 3,
        )
    }

    private fun colorNearArgb(pixel: Int, expected: Int, threshold: Int): Boolean {
        val a1 = pixel ushr 24 and 0xFF
        val r1 = pixel shr 16 and 0xFF
        val g1 = pixel shr 8 and 0xFF
        val b1 = pixel and 0xFF
        val a2 = expected ushr 24 and 0xFF
        val r2 = expected shr 16 and 0xFF
        val g2 = expected shr 8 and 0xFF
        val b2 = expected and 0xFF
        return kotlin.math.abs(a1 - a2) <= threshold &&
            kotlin.math.abs(r1 - r2) <= threshold &&
            kotlin.math.abs(g1 - g2) <= threshold &&
            kotlin.math.abs(b1 - b2) <= threshold
    }

    @Composable
    private fun Pr382RajabSectionPreview() {
        RajabWorksSection(
            state = demoRajabState(),
            onOpenKhatma = {},
            onOpenAlBaqara = {},
            onOpenSalawat = {},
            onOpenAdhkar = {},
            onOpenSadaqah = {},
            onOpenSilatRahim = {},
            onOpenQiyam = {},
            onApplyRajabKhatmaGoal = {},
            showRajabKhatmaCta = true,
            onOpenMonthCertificate = {},
            onMonthCertificateLockedClick = {},
            monthCertificateUnlocked = true,
            monthCertificateHighlighted = false,
        )
    }

    @Composable
    private fun Pr382ShabanSectionPreview() {
        val unlocked = demoRajabState(shabanUnlocked = true).copy(
            khatmaShabanPagesPreview = 6,
            khatmaGoalIsShabanEnd = false,
        )
        ShabanWorksSection(
            state = unlocked,
            onOpenKhatma = {},
            onOpenAlBaqara = {},
            onOpenSalawat = {},
            onOpenAdhkar = {},
            onOpenSadaqah = {},
            onOpenSilatRahim = {},
            onOpenQiyam = {},
            onApplyShabanKhatmaGoal = {},
            showShabanKhatmaCta = true,
            onOpenMonthCertificate = {},
            onMonthCertificateLockedClick = {},
            monthCertificateUnlocked = true,
            monthCertificateHighlighted = false,
        )
    }

    @Test
    fun pr382_rajabKhatmaCardDistinctPages_light() =
        rajabScreenshot(
            baseName = "rajab-khatma-card-distinct-pages",
            dark = false,
            cropTag = RajabWorksTags.SECTION,
            maxHeightPx = 2_200,
            afterIdle = {
                onNodeWithText("أعمال رجب", substring = true).assertIsDisplayed()
                onNodeWithText("ختم القرآن في رجب", substring = true).assertIsDisplayed()
                onNodeWithText("قرأت هذا الشهر", substring = true).assertIsDisplayed()
            },
        ) { Pr382RajabSectionPreview() }

    @Test
    fun pr382_shabanKhatmaCardDistinctPages_light() =
        rajabScreenshot(
            baseName = "shaban-khatma-card-distinct-pages",
            dark = false,
            cropTag = RajabWorksTags.SHABAN_SECTION,
            maxHeightPx = 2_200,
            afterIdle = {
                onNodeWithText("أعمال شعبان", substring = true).assertIsDisplayed()
                onNodeWithText("ختم القرآن في شعبان", substring = true).assertIsDisplayed()
                onNodeWithText("قرأت هذا الشهر", substring = true).assertIsDisplayed()
            },
        ) { Pr382ShabanSectionPreview() }

    @Test
    fun pr382_monthCertificateKhatmaDistinctPages_dark() =
        rajabScreenshot(
            baseName = "rajab-month-certificate-khatma-distinct-pages",
            dark = true,
            cropTag = RajabMonthCertificateCardTags.CARD,
            maxHeightPx = 3_600,
            afterIdle = {
                onNodeWithText("٤٥ صفحة دون تكرار", substring = true).assertIsDisplayed()
            },
        ) { RajabMonthCertificateCardPreview(withSadaqa = true) }

    @Composable
    private fun RajabDetailProgressScreenshot(label: String, progress: Float) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = RajabUiTheme.cardSurface(),
            border = androidx.compose.foundation.BorderStroke(1.dp, RajabUiTheme.border()),
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(text = label, style = MaterialTheme.typography.bodyMedium, color = RajabUiTheme.bodyText())
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    color = RajabUiTheme.accent(),
                    trackColor = RajabUiTheme.trackColor(),
                )
            }
        }
    }

}
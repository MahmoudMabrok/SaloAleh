package tools.mo3ta.salo.ui.quran

import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.sherifshabans.mushaf.Ayah
import io.github.sherifshabans.mushaf.MushafColors
import io.github.sherifshabans.mushaf.MushafFont
import io.github.sherifshabans.mushaf.Quran
import io.github.sherifshabans.mushaf.PageTurn
import io.github.sherifshabans.mushaf.rememberMushafPagerState
import io.github.sherifshabans.mushaf.toArabicDigits
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.mushaf_reader_settings_cd
import tools.mo3ta.salo.data.quran.MushafLastPagePrefs
import tools.mo3ta.salo.data.quran.MushafLineSpacing
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.data.quran.MushafPageLettersIntroStore
import tools.mo3ta.salo.data.quran.MushafTapTurnOnboardingStore
import tools.mo3ta.salo.data.quran.MushafTextSize
import tools.mo3ta.salo.data.quran.PageDwellCounter
import tools.mo3ta.salo.domain.MushafPageCreditFeedback

actual val mushafReaderAvailable: Boolean = true

/** Minimum touch target for the pinned reader settings control. */
internal val MUSHAF_READER_SETTINGS_TOUCH_SIZE = 48.dp

/** Gap between the bottom of the settings button and the page frame. */
private val MUSHAF_READER_SETTINGS_BELOW_BUTTON_GAP = 8.dp

/** Space reserved above page content so pinned settings never sit over mushaf text. */
@Composable
internal fun mushafReaderSettingsReservedTopPadding(showSettingsChrome: Boolean): androidx.compose.ui.unit.Dp {
    if (!showSettingsChrome) return 0.dp
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    return statusTop + MUSHAF_READER_SETTINGS_TOUCH_SIZE + MUSHAF_READER_SETTINGS_BELOW_BUTTON_GAP
}

/** The Mushaf is drawn from text inside the app, so it is always ready: nothing to download. */
@Composable
actual fun rememberMushafAccess(): MushafAccess =
    remember { MushafAccess(MushafStatus.Ready, null, startDownload = {}) }

@Composable
actual fun QuranMushafReader(
    initialPage: Int?,
    alreadyCounted: Set<Int>,
    onPageQualified: (Int) -> MushafPageCreditFeedback?,
    onClose: () -> Unit,
    modifier: Modifier,
    persistLastPage: Boolean,
    fullScreen: Boolean,
) {
    val context = LocalContext.current
    val prefs: MushafReaderPreferences = koinInject()
    val startPage = remember(initialPage) {
        (initialPage ?: MushafLastPagePrefs.lastPage(context) ?: 1).coerceIn(1, Quran.PAGE_COUNT)
    }
    val prefsRevision by prefs.revisionFlow.collectAsState()
    val pageCurl by prefs.pageCurlFlow.collectAsState()
    val textSize by prefs.textSizeFlow.collectAsState()
    val lineSpacing by prefs.lineSpacingFlow.collectAsState()
    val darkPaper = remember(prefsRevision) { prefs.darkPaper }
    val twoPageSpread = remember(prefsRevision) { prefs.twoPageSpread }
    val style = remember(prefsRevision) { prefs.style }
    val divisionMarks = remember(prefsRevision) { prefs.divisionMarks }
    val pageNumberSize = remember(prefsRevision) { prefs.pageNumberSize }
    val frameSpacing = remember(prefsRevision) { prefs.frameSpacing }
    val colors = mushafColors(darkPaper)
    val decoration = remember(style, divisionMarks, pageNumberSize, frameSpacing, textSize) {
        mushafDecoration(style, divisionMarks, pageNumberSize, frameSpacing, textSize)
    }
    val fittedHeight = mushafUsesFittedPageHeight(lineSpacing, textSize)
    val pageTurn = if (fittedHeight) PageTurn.Slide else mushafPageTurn(pageCurl)
    val spread = mushafSpread(twoPageSpread)
    val maxFontSize = mushafMaxFontSize(textSize)
    val state = rememberMushafPagerState(initialPage = startPage)
    val counter = remember { PageDwellCounter(alreadyCounted) }
    val credit by rememberUpdatedState(onPageQualified)
    var creditToast by remember { mutableStateOf<MushafPageCreditFeedback?>(null) }
    var creditToastVisible by remember { mutableStateOf(false) }
    var creditToastGeneration by remember { mutableIntStateOf(0) }
    fun publishCredit(page: Int) {
        credit(page)?.let { feedback ->
            creditToast = feedback
            creditToastVisible = true
            creditToastGeneration++
        }
    }
    LaunchedEffect(creditToastGeneration) {
        if (!creditToastVisible) return@LaunchedEffect
        val feedback = creditToast ?: return@LaunchedEffect
        val generation = creditToastGeneration
        val holdMs = when (feedback) {
            is MushafPageCreditFeedback.DailyMilestone -> 3_500L
            is MushafPageCreditFeedback.PageLetters -> 2_800L
            else -> 2_200L
        }
        delay(holdMs)
        if (generation == creditToastGeneration) {
            creditToastVisible = false
        }
    }
    // The frame draws the surah/juz running head when division marks are on.
    val frameOwnsChrome = decoration.pageFrame && decoration.divisionMarks
    // A page counts after it has been on screen for a while (PageDwellCounter).
    LaunchedEffect(state, counter, persistLastPage) {
        snapshotFlow { state.currentPage + 1 }.collect { page ->
            if (persistLastPage) {
                MushafLastPagePrefs.setLastPage(context, page)
            }
            counter.onPageRendered(page, SystemClock.elapsedRealtime())?.let(::publishCredit)
        }
    }
    LaunchedEffect(state, counter) {
        while (true) {
            delay(1_000)
            counter.onPageRendered(state.currentPage + 1, SystemClock.elapsedRealtime())?.let(::publishCredit)
        }
    }
    DisposableEffect(counter) {
        onDispose { counter.flush(SystemClock.elapsedRealtime())?.let(::publishCredit) }
    }

    val readerBody: @Composable (Modifier) -> Unit = { bodyModifier ->
        Box(bodyModifier) {
            MushafReaderBody(
                startPage = startPage,
                state = state,
                colors = colors,
                decoration = decoration,
                pageTurn = pageTurn,
                spread = spread,
                maxFontSize = maxFontSize,
                textSize = textSize,
                lineSpacing = lineSpacing,
                frameOwnsChrome = frameOwnsChrome,
                showSettingsChrome = false,
                fillViewport = fullScreen,
                modifier = Modifier.fillMaxSize(),
            )
            MushafPageCreditToast(
                feedback = creditToast,
                visible = creditToastVisible,
                darkPaper = darkPaper,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp),
            )
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (fullScreen) {
            BackHandler(onBack = onClose)
            readerBody(
                modifier
                    .fillMaxSize()
                    .background(colors.paper)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            )
        } else {
            Dialog(
                onDismissRequest = onClose,
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                readerBody(modifier.fillMaxSize())
            }
        }
    }
}

/** Mushaf pager column without the dialog window — used in-app and in Robolectric snapshots. */
@Composable
internal fun MushafReaderBody(
    startPage: Int,
    modifier: Modifier = Modifier,
    state: PagerState = rememberMushafPagerState(initialPage = startPage),
    prefs: MushafReaderPreferences = koinInject(),
    colors: MushafColors? = null,
    decoration: io.github.sherifshabans.mushaf.MushafDecoration? = null,
    pageTurn: io.github.sherifshabans.mushaf.PageTurn? = null,
    spread: io.github.sherifshabans.mushaf.MushafSpread? = null,
    maxFontSize: Float? = null,
    textSize: MushafTextSize? = null,
    lineSpacing: MushafLineSpacing? = null,
    frameOwnsChrome: Boolean? = null,
    showSettingsChrome: Boolean = false,
    pagePaddingBottom: androidx.compose.ui.unit.Dp = 2.dp,
    pagerBeyondViewport: Int = 1,
    fillViewport: Boolean = false,
    /** When null, uses [MushafTapTurnOnboardingStore]; when set, forces show/hide (screenshots). */
    tapTurnOnboardingOverride: Boolean? = null,
    /** When null, uses [MushafPageLettersIntroStore]; when set, forces show/hide (screenshots). */
    pageLettersIntroOverride: Boolean? = null,
) {
    val onboardingStore: MushafTapTurnOnboardingStore = koinInject()
    val lettersIntroStore: MushafPageLettersIntroStore = koinInject()
    var showTapTurnOnboarding by remember(tapTurnOnboardingOverride) {
        mutableStateOf(tapTurnOnboardingOverride ?: onboardingStore.shouldShow())
    }
    var showPageLettersIntro by remember(pageLettersIntroOverride, showTapTurnOnboarding) {
        mutableStateOf(
            pageLettersIntroOverride
                ?: (lettersIntroStore.shouldShow() && !showTapTurnOnboarding),
        )
    }
    LaunchedEffect(showTapTurnOnboarding, pageLettersIntroOverride) {
        if (pageLettersIntroOverride != null) return@LaunchedEffect
        if (!showTapTurnOnboarding && lettersIntroStore.shouldShow()) {
            showPageLettersIntro = true
        }
    }
    val prefsRevision by prefs.revisionFlow.collectAsState()
    val pageCurl by prefs.pageCurlFlow.collectAsState()
    val flowTextSize by prefs.textSizeFlow.collectAsState()
    val flowLineSpacing by prefs.lineSpacingFlow.collectAsState()
    val resolvedTextSize = textSize ?: flowTextSize
    val resolvedLineSpacing = lineSpacing ?: flowLineSpacing
    val darkPaper = remember(prefsRevision) { prefs.darkPaper }
    val resolvedColors = colors ?: mushafColors(darkPaper)
    val resolvedDecoration = decoration ?: remember(
        prefsRevision,
        resolvedTextSize,
    ) {
        mushafDecoration(
            prefs.style,
            prefs.divisionMarks,
            prefs.pageNumberSize,
            prefs.frameSpacing,
            resolvedTextSize,
        )
    }
    val fitted = mushafUsesFittedPageHeight(resolvedLineSpacing, resolvedTextSize)
    val resolvedPageTurn = pageTurn ?: if (fitted) PageTurn.Slide else mushafPageTurn(pageCurl)
    val resolvedSpread = spread ?: mushafSpread(prefs.twoPageSpread)
    val resolvedMaxFontSize = maxFontSize ?: mushafMaxFontSize(resolvedTextSize)
    val ownsChrome = frameOwnsChrome ?: (resolvedDecoration.pageFrame && resolvedDecoration.divisionMarks)
    var showSettingsSheet by remember { mutableStateOf(false) }
    val settingsReservedTop = mushafReaderSettingsReservedTopPadding(showSettingsChrome)

    Box(
        modifier
            .fillMaxSize()
            .background(resolvedColors.paper),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = settingsReservedTop),
        ) {
            if (!ownsChrome) {
                ReaderRunningHeader(page = state.currentPage + 1, colors = resolvedColors)
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                MushafReaderPager(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    colors = resolvedColors,
                    decoration = resolvedDecoration,
                    showHeaders = false,
                    pageTurn = resolvedPageTurn,
                    spread = resolvedSpread,
                    maxFontSize = resolvedMaxFontSize,
                    textSize = resolvedTextSize,
                    lineSpacing = resolvedLineSpacing,
                    pagePadding = PaddingValues(
                        start = 4.dp,
                        end = 4.dp,
                        top = 2.dp,
                        bottom = pagePaddingBottom,
                    ),
                    pagerBeyondViewport = pagerBeyondViewport,
                    fillViewport = fillViewport,
                )
                MushafTapTurnOverlay(pagerState = state, modifier = Modifier.fillMaxSize())
                if (showTapTurnOnboarding) {
                    MushafTapTurnOnboardingOverlay(
                        darkPaper = darkPaper,
                        onDismiss = {
                            if (tapTurnOnboardingOverride == null) {
                                onboardingStore.markSeen()
                            }
                            showTapTurnOnboarding = false
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (showPageLettersIntro) {
                    MushafPageLettersIntroOverlay(
                        darkPaper = darkPaper,
                        onOpenSettings = { showSettingsSheet = true },
                        onDismiss = {
                            if (pageLettersIntroOverride == null) {
                                lettersIntroStore.markSeen()
                            }
                            showPageLettersIntro = false
                        },
                    )
                }
            }
        }
        if (showSettingsChrome) {
            MushafReaderSettingsButton(
                darkPaper = darkPaper,
                colors = resolvedColors,
                onClick = { showSettingsSheet = true },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding(),
            )
        }
        if (showSettingsSheet) {
            MushafReaderSettingsSheet(
                onDismiss = { showSettingsSheet = false },
                paperIsDark = darkPaper,
            )
        }
    }
}

@Composable
internal fun MushafReaderSettingsButton(
    darkPaper: Boolean,
    colors: MushafColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(MUSHAF_READER_SETTINGS_TOUCH_SIZE)
            .testTag("mushaf_reader_settings"),
    ) {
        Surface(
            shape = CircleShape,
            color = colors.paper.copy(alpha = 0.92f),
            shadowElevation = 2.dp,
            border = BorderStroke(
                1.dp,
                Color.Black.copy(alpha = if (darkPaper) 0.35f else 0.12f),
            ),
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(Res.string.mushaf_reader_settings_cd),
                tint = if (darkPaper) Color(0xFFD4C4A8) else Color(0xFF6B5A3E),
                modifier = Modifier.padding(12.dp).size(24.dp),
            )
        }
    }
}

/** Surah and juz above the page, when the frame is not drawing that head itself. */
@Composable
private fun ReaderRunningHeader(page: Int, colors: MushafColors) {
    val context = LocalContext.current
    val ayahs by produceState<List<Ayah>?>(null, page) {
        value = Quran.load(context).filter { it.page == page }
    }
    val first = ayahs?.firstOrNull()
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        BasicText(
            text = first?.let { "سُورَةُ " + Quran.surah(it.surah).nameArabic } ?: "",
            style = TextStyle(fontFamily = MushafFont, fontSize = 15.sp, color = colors.marker),
        )
        BasicText(
            text = first?.let { "الجزء " + toArabicDigits(it.juz) } ?: "",
            style = TextStyle(fontSize = 15.sp, color = colors.marker),
        )
    }
}


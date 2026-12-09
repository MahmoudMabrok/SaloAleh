package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.sherifshabans.mushaf.MushafColors
import io.github.sherifshabans.mushaf.MushafDecoration
import io.github.sherifshabans.mushaf.MushafPage
import io.github.sherifshabans.mushaf.MushafPager
import io.github.sherifshabans.mushaf.MushafSpread
import io.github.sherifshabans.mushaf.PageTurn
import io.github.sherifshabans.mushaf.Quran
import tools.mo3ta.salo.data.quran.MushafLineSpacing
import tools.mo3ta.salo.data.quran.MushafTextSize

/** mushaf-text `MushafPage` fallback aspect when height is unbounded. */
internal const val MUSHAF_PAGE_ASPECT = 1.62f

private val SPREAD_MIN_WIDTH = 600.dp

/** Tag on the laid-out page canvas for Robolectric captures (full height). */
internal const val MUSHAF_PAGE_CAPTURE_TAG = "mushaf_page_capture"

/** Tag on the vertical scroll host when the fitted page is taller than the viewport. */
internal const val MUSHAF_PAGE_SCROLL_TAG = "mushaf_page_scroll"

/**
 * Pager for the in-app reader. When [mushafUsesFittedPageHeight] is false the library
 * [MushafPager] fills the viewport (looser vertical pitch). Otherwise each page uses a
 * shorter fixed canvas so pitch = height / 15 stays tight (library has no line-spacing API).
 */
@Composable
internal fun MushafReaderPager(
    modifier: Modifier,
    state: PagerState,
    colors: MushafColors,
    decoration: MushafDecoration,
    pageTurn: PageTurn,
    spread: MushafSpread,
    maxFontSize: Float,
    textSize: MushafTextSize,
    lineSpacing: MushafLineSpacing,
    pagePadding: PaddingValues,
    showHeaders: Boolean,
) {
    if (mushafUsesFittedPageHeight(lineSpacing, textSize)) {
        MushafReaderFittedPager(
            modifier = modifier,
            state = state,
            colors = colors,
            decoration = decoration,
            spread = spread,
            maxFontSize = maxFontSize,
            textSize = textSize,
            lineSpacing = lineSpacing,
            pagePadding = pagePadding,
        )
    } else {
        MushafPager(
            modifier = modifier,
            state = state,
            colors = colors,
            decoration = decoration,
            showHeaders = showHeaders,
            pageTurn = pageTurn,
            spread = spread,
            maxFontSize = maxFontSize,
            pagePadding = pagePadding,
        )
    }
}

@Composable
private fun MushafReaderFittedPager(
    modifier: Modifier,
    state: PagerState,
    colors: MushafColors,
    decoration: MushafDecoration,
    spread: MushafSpread,
    maxFontSize: Float,
    textSize: MushafTextSize,
    lineSpacing: MushafLineSpacing,
    pagePadding: PaddingValues,
) {
    val outerDirection = LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(modifier.background(colors.paper)) {
            val spreadActive = spread == MushafSpread.Auto && maxWidth >= SPREAD_MIN_WIDTH
            val pageSlot: @Composable (Int) -> Unit = { index ->
                FittedPageSlot(
                    pageIndex = index,
                    outerDirection = outerDirection,
                    colors = colors,
                    decoration = decoration,
                    maxFontSize = maxFontSize,
                    textSize = textSize,
                    lineSpacing = lineSpacing,
                    pagePadding = pagePadding,
                    viewportHeight = maxHeight,
                )
            }
            HorizontalPager(
                state = state,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
                key = { it },
            ) { index ->
                if (!spreadActive) {
                    pageSlot(index)
                } else {
                    val (right, left) = spreadPair(index + 1)
                    Row(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            pageSlot(right - 1)
                        }
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            if (left != null) pageSlot(left - 1)
                        }
                    }
                }
            }
        }
    }
}

/** Madinah spread: odd page right, even left; page 1 has empty left. */
private fun spreadPair(page: Int): Pair<Int, Int?> {
    if (page == 1) return 1 to null
    val left = if (page % 2 == 0) page else page + 1
    return (left - 1) to left
}

@Composable
private fun FittedPageSlot(
    pageIndex: Int,
    outerDirection: LayoutDirection,
    colors: MushafColors,
    decoration: MushafDecoration,
    maxFontSize: Float,
    textSize: MushafTextSize,
    lineSpacing: MushafLineSpacing,
    pagePadding: PaddingValues,
    viewportHeight: androidx.compose.ui.unit.Dp,
) {
    CompositionLocalProvider(LocalLayoutDirection provides outerDirection) {
        val page = pageIndex + 1
        val context = LocalContext.current
        val ayahs by produceState<List<io.github.sherifshabans.mushaf.Ayah>?>(null, page) {
            value = Quran.load(context).filter { it.page == page }
        }
        val scroll = rememberScrollState()
        Column(Modifier.fillMaxSize().padding(pagePadding)) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val pageHeight = mushafPageCanvasHeight(maxWidth, textSize, lineSpacing)
                val scrollable = pageHeight > maxHeight
                val hostModifier = if (scrollable) {
                    Modifier
                        .fillMaxSize()
                        .testTag(MUSHAF_PAGE_SCROLL_TAG)
                        .verticalScroll(scroll)
                } else {
                    Modifier.fillMaxSize()
                }
                Box(
                    hostModifier,
                    contentAlignment = if (scrollable) Alignment.TopCenter else Alignment.Center,
                ) {
                    MushafReaderPageCanvas(
                        ayahs = ayahs ?: emptyList(),
                        colors = colors,
                        decoration = decoration,
                        maxFontSize = maxFontSize,
                        pageHeight = pageHeight,
                        captureTag = if (scrollable) null else MUSHAF_PAGE_CAPTURE_TAG,
                    )
                }
            }
        }
    }
}

/**
 * Single mushaf page at an explicit height (width × aspect × factors). The library divides
 * that height by 15 lines — a shorter canvas brings lines closer without scaling glyphs.
 */
@Composable
internal fun MushafReaderPageCanvas(
    ayahs: List<io.github.sherifshabans.mushaf.Ayah>,
    colors: MushafColors,
    decoration: MushafDecoration,
    maxFontSize: Float,
    pageHeight: androidx.compose.ui.unit.Dp,
    captureTag: String? = null,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val pageModifier = Modifier
            .fillMaxWidth()
            .height(pageHeight)
            .then(if (captureTag != null) Modifier.testTag(captureTag) else Modifier)
        MushafPage(
            ayahs = ayahs,
            modifier = pageModifier,
            colors = colors,
            decoration = decoration,
            maxFontSize = maxFontSize,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
        )
    }
}
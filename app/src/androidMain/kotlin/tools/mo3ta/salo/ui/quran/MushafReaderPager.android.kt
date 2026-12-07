package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import tools.mo3ta.salo.data.quran.MushafTextSize

/** mushaf-text `MushafPage` fallback aspect when height is unbounded. */
internal const val MUSHAF_PAGE_ASPECT = 1.62f

/** Tag on the laid-out page canvas for Robolectric `captureToImage` (full height). */
internal const val MUSHAF_PAGE_CAPTURE_TAG = "mushaf_page_capture"

/**
 * Pager for the in-app reader. [MushafTextSize.Large] and [MushafTextSize.Larger] use a
 * taller page inside a vertical scroll so text can grow without `graphicsLayer` clipping.
 * Page curl is only supported on the library pager (viewport-fitted pages).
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
    pagePadding: PaddingValues,
    showHeaders: Boolean,
) {
    if (textSize.scrollableLayout) {
        MushafReaderScrollablePager(
            modifier = modifier,
            state = state,
            colors = colors,
            decoration = decoration,
            maxFontSize = maxFontSize,
            textSize = textSize,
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
private fun MushafReaderScrollablePager(
    modifier: Modifier,
    state: PagerState,
    colors: MushafColors,
    decoration: MushafDecoration,
    maxFontSize: Float,
    textSize: MushafTextSize,
    pagePadding: PaddingValues,
) {
    val outerDirection = LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        HorizontalPager(
            state = state,
            modifier = modifier.background(colors.paper),
            beyondViewportPageCount = 1,
            key = { it },
        ) { index ->
            CompositionLocalProvider(LocalLayoutDirection provides outerDirection) {
                val page = index + 1
                val context = LocalContext.current
                val ayahs by produceState<List<io.github.sherifshabans.mushaf.Ayah>?>(null, page) {
                    value = Quran.load(context).filter { it.page == page }
                }
                val scroll = rememberScrollState()
                Column(Modifier.fillMaxSize().padding(pagePadding)) {
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(scroll),
                    ) {
                        MushafReaderPageCanvas(
                            ayahs = ayahs ?: emptyList(),
                            colors = colors,
                            decoration = decoration,
                            maxFontSize = maxFontSize,
                            textSize = textSize,
                            captureTag = MUSHAF_PAGE_CAPTURE_TAG,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Single mushaf page at a width-driven height. Used inside the scrollable pager and screenshots.
 */
@Composable
internal fun MushafReaderPageCanvas(
    ayahs: List<io.github.sherifshabans.mushaf.Ayah>,
    colors: MushafColors,
    decoration: MushafDecoration,
    maxFontSize: Float,
    textSize: MushafTextSize,
    captureTag: String? = null,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val pageHeight = maxWidth * MUSHAF_PAGE_ASPECT * textSize.layoutHeightFactor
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

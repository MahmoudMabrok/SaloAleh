package tools.mo3ta.salo.ui.quran

import androidx.compose.ui.unit.Dp
import io.github.sherifshabans.mushaf.MushafColors
import io.github.sherifshabans.mushaf.MushafDecoration
import io.github.sherifshabans.mushaf.MushafSpread
import io.github.sherifshabans.mushaf.PageTurn
import tools.mo3ta.salo.data.quran.MushafFrameSpacing
import tools.mo3ta.salo.data.quran.MushafLineSpacing
import tools.mo3ta.salo.data.quran.MushafPageNumberSize
import tools.mo3ta.salo.data.quran.MushafStyle
import tools.mo3ta.salo.data.quran.MushafTextSize

/** The decoration the reader draws for the saved options. */
internal fun mushafDecoration(
    style: MushafStyle,
    divisionMarks: Boolean,
    pageNumberSize: MushafPageNumberSize,
    frameSpacing: MushafFrameSpacing,
    textSize: MushafTextSize = MushafTextSize.Default,
): MushafDecoration {
    val base = when (style) {
        MushafStyle.Classic -> MushafDecoration.Classic
        MushafStyle.Modern -> MushafDecoration.Modern
        MushafStyle.Madinah -> MushafDecoration.Madinah
        MushafStyle.Cairo -> MushafDecoration.Cairo
        MushafStyle.Diyanet -> MushafDecoration.Diyanet
        MushafStyle.IndoPak -> MushafDecoration.IndoPak
    }
    val (textGap, outer, inner, top, bottom) = when (textSize) {
        MushafTextSize.Large -> FrameInsets(
            textGap = frameSpacing.textGap - 2f,
            outer = frameSpacing.outer - 1f,
            inner = frameSpacing.inner - 0.5f,
            top = frameSpacing.top,
            bottom = frameSpacing.bottom - 2f,
        )
        MushafTextSize.Larger -> FrameInsets(
            textGap = frameSpacing.textGap - 3f,
            outer = frameSpacing.outer - 1.5f,
            inner = frameSpacing.inner - 0.5f,
            top = frameSpacing.top,
            bottom = frameSpacing.bottom - 3f,
        )
        else -> FrameInsets(
            textGap = frameSpacing.textGap,
            outer = frameSpacing.outer,
            inner = frameSpacing.inner,
            top = frameSpacing.top,
            bottom = frameSpacing.bottom,
        )
    }
    return base.copy(
        divisionMarks = divisionMarks,
        pageNumberScale = pageNumberSize.scale,
        textGap = textGap.coerceAtLeast(4f),
        frameOuterMargin = outer.coerceAtLeast(2f),
        frameInnerMargin = inner.coerceAtLeast(1f),
        frameTopMargin = top,
        frameBottomMargin = bottom.coerceAtLeast(10f),
    )
}

private data class FrameInsets(
    val textGap: Float,
    val outer: Float,
    val inner: Float,
    val top: Float,
    val bottom: Float,
)

internal fun mushafColors(darkPaper: Boolean): MushafColors =
    if (darkPaper) MushafColors.Dark else MushafColors.Light

internal fun mushafPageTurn(pageCurl: Boolean): PageTurn =
    if (pageCurl) PageTurn.Curl else PageTurn.Slide

internal fun mushafSpread(twoPageSpread: Boolean): MushafSpread =
    if (twoPageSpread) MushafSpread.Auto else MushafSpread.Single

internal fun mushafMaxFontSize(textSize: MushafTextSize): Float = textSize.maxFontSizeSp

/**
 * True when each page should use a fixed canvas height (not fill the viewport).
 * ضيّق always; أكبر / أكبر جدًا always; عادي on أصغر/افتراضي uses library pager (full viewport).
 */
internal fun mushafUsesFittedPageHeight(lineSpacing: MushafLineSpacing, textSize: MushafTextSize): Boolean =
    lineSpacing == MushafLineSpacing.Compact || textSize.scrollableLayout

/** Page canvas height in dp: width × [MUSHAF_PAGE_ASPECT] × text layout × line-spacing multiplier. */
internal fun mushafPageCanvasHeight(width: Dp, textSize: MushafTextSize, lineSpacing: MushafLineSpacing): Dp =
    width * MUSHAF_PAGE_ASPECT * textSize.layoutHeightFactor * lineSpacing.canvasHeightMultiplier
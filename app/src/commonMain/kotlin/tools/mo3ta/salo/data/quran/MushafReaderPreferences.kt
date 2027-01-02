package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Reader options for the text Mushaf. Stored on the device (not the account):
 * [tools.mo3ta.salo.data.session.LocalAccountReset] keeps these keys.
 *
 * Defaults match mushaf-text 1.6.0 except the page turn: the library's own
 * default is a slide, and this app turns the leaf ([pageCurl] on) so a page
 * peels like a bound mushaf. Classic frame, light paper, one page, division
 * marks off, page-number scale 0.72, library frame margins.
 */
class MushafReaderPreferences(private val settings: Settings) {
    private val pageCurlState = MutableStateFlow(settings.getBoolean(KEY_CURL, true))
    private val revisionState = MutableStateFlow(0)

    /** Bumps when any reader option changes so an open mushaf can recompose. */
    val revisionFlow: StateFlow<Int> = revisionState.asStateFlow()

    private fun bumpRevision() {
        revisionState.value = revisionState.value + 1
    }

    var style: MushafStyle
        get() = MushafStyle.fromKey(settings.getString(KEY_STYLE, MushafStyle.Classic.key))
        set(value) {
            settings.putString(KEY_STYLE, value.key)
            bumpRevision()
        }

    var darkPaper: Boolean
        get() = settings.getBoolean(KEY_DARK, false)
        set(value) {
            settings.putBoolean(KEY_DARK, value)
            bumpRevision()
        }

    /**
     * Leaf turn. Absent key means on, so an install that never opened the
     * toggle still peels the page. A stored false stays off.
     * [pageCurlFlow] is the value the reader collects; writing [pageCurl]
     * updates the flow and the store together.
     */
    var pageCurl: Boolean
        get() = pageCurlState.value
        set(value) {
            pageCurlState.value = value
            settings.putBoolean(KEY_CURL, value)
            bumpRevision()
        }

    val pageCurlFlow: StateFlow<Boolean> = pageCurlState.asStateFlow()

    var twoPageSpread: Boolean
        get() = settings.getBoolean(KEY_SPREAD, false)
        set(value) {
            settings.putBoolean(KEY_SPREAD, value)
            bumpRevision()
        }

    /** Margin medallions and the running head inside the frame. */
    var divisionMarks: Boolean
        get() = settings.getBoolean(KEY_MARKS, false)
        set(value) {
            settings.putBoolean(KEY_MARKS, value)
            bumpRevision()
        }

    var pageNumberSize: MushafPageNumberSize
        get() = MushafPageNumberSize.fromKey(settings.getString(KEY_PAGE_NUMBER, MushafPageNumberSize.Default.key))
        set(value) {
            settings.putString(KEY_PAGE_NUMBER, value.key)
            bumpRevision()
        }

    var frameSpacing: MushafFrameSpacing
        get() = MushafFrameSpacing.fromKey(settings.getString(KEY_FRAME_SPACING, MushafFrameSpacing.Default.key))
        set(value) {
            settings.putString(KEY_FRAME_SPACING, value.key)
            bumpRevision()
        }

    private val textSizeState =
        MutableStateFlow(MushafTextSize.fromKey(settings.getString(KEY_TEXT_SIZE, MushafTextSize.Default.key)))

    /**
     * Ayah text scale (mushaf-text `maxFontSize` cap in sp).
     * [textSizeFlow] is what the open reader collects; writes update the flow and store together.
     */
    var textSize: MushafTextSize
        get() = textSizeState.value
        set(value) {
            textSizeState.value = value
            settings.putString(KEY_TEXT_SIZE, value.key)
            bumpRevision()
        }

    val textSizeFlow: StateFlow<MushafTextSize> = textSizeState.asStateFlow()

    private val lineSpacingState =
        MutableStateFlow(
            MushafLineSpacing.fromKey(settings.getString(KEY_LINE_SPACING, MushafLineSpacing.Compact.key)),
        )

    /**
     * Vertical pitch between the fifteen page lines (shorter page canvas in the reader).
     * [lineSpacingFlow] is what the open reader collects; writes update the flow and store together.
     */
    var lineSpacing: MushafLineSpacing
        get() = lineSpacingState.value
        set(value) {
            lineSpacingState.value = value
            settings.putString(KEY_LINE_SPACING, value.key)
            bumpRevision()
        }

    val lineSpacingFlow: StateFlow<MushafLineSpacing> = lineSpacingState.asStateFlow()

    /**
     * After each credited page, show a chip with that page's Arabic letter count.
     * Absent key defaults to on.
     */
    var showPageLettersAfterCredit: Boolean
        get() = settings.getBoolean(KEY_PAGE_LETTERS_CHIP, true)
        set(value) {
            settings.putBoolean(KEY_PAGE_LETTERS_CHIP, value)
            bumpRevision()
        }

    private companion object {
        const val KEY_STYLE = "mushaf_style"
        const val KEY_DARK = "mushaf_dark"
        const val KEY_CURL = "mushaf_page_curl"
        const val KEY_SPREAD = "mushaf_spread"
        const val KEY_MARKS = "mushaf_division_marks"
        const val KEY_PAGE_NUMBER = "mushaf_page_number"
        const val KEY_FRAME_SPACING = "mushaf_frame_spacing"
        const val KEY_TEXT_SIZE = "mushaf_text_size"
        const val KEY_LINE_SPACING = "mushaf_line_spacing"
        const val KEY_PAGE_LETTERS_CHIP = "mushaf_page_letters_chip"
    }
}

/** Printed look. Page breaks stay Madinah for every value. */
enum class MushafStyle(val key: String, val divisionMarksByDefault: Boolean) {
    Classic("classic", false),
    Modern("modern", false),
    Madinah("madinah", true),
    Cairo("cairo", true),
    Diyanet("diyanet", true),
    IndoPak("indopak", true),
    ;

    companion object {
        fun fromKey(key: String): MushafStyle = entries.firstOrNull { it.key == key } ?: Classic
    }
}

/**
 * How much of the frame medallion the page number fills.
 * [Default] is the library's `DEFAULT_PAGE_NUMBER_SCALE` (0.72).
 * [Large] is 1, which fills the disk. [Compact] is smaller than the default.
 */
enum class MushafPageNumberSize(val key: String, val scale: Float) {
    Compact("compact", 0.5f),
    Default("default", 0.72f),
    Large("large", 1f),
    ;

    companion object {
        fun fromKey(key: String): MushafPageNumberSize = entries.firstOrNull { it.key == key } ?: Default
    }
}

/**
 * Frame insets on [MushafDecoration].
 * [Default] is the library default (text gap 8, outer 5, inner 2, top 1.5, bottom 14).
 * [Wide] is the spacing from before those defaults changed (5 / 9 / 3 / 2 / 19).
 */
/**
 * Upper bound (sp) passed to mushaf-text's `maxFontSize`. The page still fits its
 * widest line to the width; the default matches [MushafTextSize.LIBRARY_DEFAULT_MAX_FONT_SIZE].
 */
enum class MushafTextSize(val key: String, val maxFontSizeSp: Float) {
    Small("small", 28f),
    Default("default", 34f),
    Large("large", 40f),
    Larger("larger", 48f),
    ;

    /** Taller-than-viewport layout (vertical scroll in the reader). */
    val scrollableLayout: Boolean
        get() = this == Large || this == Larger

    /**
     * Multiplier on the library page aspect when [scrollableLayout] is true, so
     * `maxFontSize` can raise the fitted font without horizontal clipping.
     */
    val layoutHeightFactor: Float
        get() = when (this) {
            Large -> 1.18f
            Larger -> 1.36f
            else -> 1f
        }

    companion object {
        /** mushaf-text-customizable 1.6.0 `DEFAULT_MAX_FONT_SIZE`. */
        const val LIBRARY_DEFAULT_MAX_FONT_SIZE = 34f

        fun fromKey(key: String): MushafTextSize = entries.firstOrNull { it.key == key } ?: Default
    }
}

/**
 * Line spacing in the reader. The library lays out fifteen lines in the page height it is given;
 * [Compact] uses a shorter canvas ([canvasHeightMultiplier] on width × aspect) so lines sit closer.
 */
enum class MushafLineSpacing(val key: String, val canvasHeightMultiplier: Float) {
    Compact("compact", 0.90f),
    Normal("normal", 1f),
    ;

    companion object {
        fun fromKey(key: String): MushafLineSpacing = entries.firstOrNull { it.key == key } ?: Compact
    }
}

enum class MushafFrameSpacing(
    val key: String,
    val textGap: Float,
    val outer: Float,
    val inner: Float,
    val top: Float,
    val bottom: Float,
) {
    Default("default", textGap = 8f, outer = 5f, inner = 2f, top = 1.5f, bottom = 14f),
    Wide("wide", textGap = 5f, outer = 9f, inner = 3f, top = 2f, bottom = 19f),
    ;

    companion object {
        fun fromKey(key: String): MushafFrameSpacing = entries.firstOrNull { it.key == key } ?: Default
    }
}

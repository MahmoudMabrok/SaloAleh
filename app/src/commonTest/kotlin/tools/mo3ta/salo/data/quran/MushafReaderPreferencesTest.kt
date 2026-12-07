package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MushafReaderPreferencesTest {

    @Test
    fun defaultsMatchTheLibraryAndTheCurrentReader() {
        val prefs = MushafReaderPreferences(MapSettings())

        assertEquals(MushafStyle.Classic, prefs.style)
        assertFalse(prefs.darkPaper)
        assertTrue(prefs.pageCurl)
        assertTrue(prefs.pageCurlFlow.value)
        assertFalse(prefs.twoPageSpread)
        assertFalse(prefs.divisionMarks)
        assertEquals(MushafPageNumberSize.Default, prefs.pageNumberSize)
        assertEquals(0.72f, prefs.pageNumberSize.scale)
        assertEquals(MushafFrameSpacing.Default, prefs.frameSpacing)
        assertEquals(MushafTextSize.Default, prefs.textSize)
        assertEquals(MushafTextSize.LIBRARY_DEFAULT_MAX_FONT_SIZE, prefs.textSize.maxFontSizeSp)
        assertEquals(MushafTextSize.LIBRARY_DEFAULT_MAX_FONT_SIZE, MushafTextSize.Default.maxFontSizeSp)
        assertEquals(MushafTextSize.Default, prefs.textSizeFlow.value)
        assertEquals(MushafLineSpacing.Compact, prefs.lineSpacing)
        assertEquals(0.90f, prefs.lineSpacing.canvasHeightMultiplier)
        assertEquals(MushafLineSpacing.Compact, prefs.lineSpacingFlow.value)
        assertEquals(8f, prefs.frameSpacing.textGap)
        assertEquals(5f, prefs.frameSpacing.outer)
        assertEquals(2f, prefs.frameSpacing.inner)
        assertEquals(1.5f, prefs.frameSpacing.top)
        assertEquals(14f, prefs.frameSpacing.bottom)
    }

    @Test
    fun roundTripAndUnknownKeysFallBack() {
        val settings = MapSettings()
        val prefs = MushafReaderPreferences(settings)

        prefs.style = MushafStyle.Diyanet
        prefs.darkPaper = true
        prefs.pageCurl = true
        prefs.twoPageSpread = true
        prefs.divisionMarks = true
        prefs.pageNumberSize = MushafPageNumberSize.Large
        prefs.frameSpacing = MushafFrameSpacing.Wide
        prefs.textSize = MushafTextSize.Larger
        prefs.lineSpacing = MushafLineSpacing.Normal

        val again = MushafReaderPreferences(settings)
        assertEquals(MushafStyle.Diyanet, again.style)
        assertEquals(true, again.darkPaper)
        assertEquals(true, again.pageCurl)
        assertEquals(true, again.twoPageSpread)
        assertEquals(true, again.divisionMarks)
        assertEquals(MushafPageNumberSize.Large, again.pageNumberSize)
        assertEquals(1f, again.pageNumberSize.scale)
        assertEquals(MushafFrameSpacing.Wide, again.frameSpacing)
        assertEquals(MushafTextSize.Larger, again.textSize)
        assertEquals(48f, again.textSize.maxFontSizeSp)
        assertEquals(MushafTextSize.Larger, again.textSizeFlow.value)
        assertEquals(MushafLineSpacing.Normal, again.lineSpacing)
        assertEquals(MushafLineSpacing.Normal, again.lineSpacingFlow.value)
        assertEquals(9f, again.frameSpacing.outer)
        assertEquals(19f, again.frameSpacing.bottom)
        assertEquals(5f, again.frameSpacing.textGap)

        settings.putString("mushaf_style", "nope")
        settings.putString("mushaf_page_number", "nope")
        settings.putString("mushaf_frame_spacing", "nope")
        settings.putString("mushaf_text_size", "nope")
        settings.putString("mushaf_line_spacing", "nope")
        assertEquals(MushafStyle.Classic, prefs.style)
        assertEquals(MushafPageNumberSize.Default, prefs.pageNumberSize)
        assertEquals(MushafFrameSpacing.Default, prefs.frameSpacing)
        assertEquals(MushafTextSize.Default, MushafReaderPreferences(settings).textSize)
        assertEquals(MushafLineSpacing.Compact, MushafReaderPreferences(settings).lineSpacing)
    }

    @Test
    fun lineSpacingFlowFollowsWrites() {
        val prefs = MushafReaderPreferences(MapSettings())
        prefs.lineSpacing = MushafLineSpacing.Normal
        assertEquals(MushafLineSpacing.Normal, prefs.lineSpacingFlow.value)
        prefs.lineSpacing = MushafLineSpacing.Compact
        assertEquals(MushafLineSpacing.Compact, prefs.lineSpacingFlow.value)
    }

    @Test
    fun textSizeFlowFollowsWrites() {
        val prefs = MushafReaderPreferences(MapSettings())
        assertEquals(MushafTextSize.Default, prefs.textSizeFlow.value)

        prefs.textSize = MushafTextSize.Small
        assertEquals(MushafTextSize.Small, prefs.textSizeFlow.value)
        assertEquals(28f, prefs.textSize.maxFontSizeSp)

        prefs.textSize = MushafTextSize.Large
        assertEquals(MushafTextSize.Large, prefs.textSizeFlow.value)
    }

    @Test
    fun storedCurlOffStaysOffAndTheFlowFollowsWrites() {
        val settings = MapSettings()
        settings.putBoolean("mushaf_page_curl", false)
        val prefs = MushafReaderPreferences(settings)

        assertFalse(prefs.pageCurl)
        assertFalse(prefs.pageCurlFlow.value)

        prefs.pageCurl = true
        assertTrue(prefs.pageCurlFlow.value)
        assertTrue(settings.getBoolean("mushaf_page_curl", false))

        prefs.pageCurl = false
        assertFalse(prefs.pageCurlFlow.value)
        assertFalse(settings.getBoolean("mushaf_page_curl", true))
    }

    @Test
    fun printStylesTurnDivisionMarksOnByDefault() {
        assertFalse(MushafStyle.Classic.divisionMarksByDefault)
        assertFalse(MushafStyle.Modern.divisionMarksByDefault)
        assertEquals(true, MushafStyle.Madinah.divisionMarksByDefault)
        assertEquals(true, MushafStyle.Cairo.divisionMarksByDefault)
        assertEquals(true, MushafStyle.Diyanet.divisionMarksByDefault)
        assertEquals(true, MushafStyle.IndoPak.divisionMarksByDefault)
    }
}

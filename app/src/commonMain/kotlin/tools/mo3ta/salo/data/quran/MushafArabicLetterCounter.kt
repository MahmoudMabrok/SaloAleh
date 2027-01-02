package tools.mo3ta.salo.data.quran

/**
 * Counts Arabic letters in Uthmanic Hafs ayah text (mushaf-text-customizable `hafs.tsv`).
 *
 * ## Letter-count rules (rasm)
 *
 * Ayah numbers and end-of-ayah rosettes are **not** in the bundled text; only verse bodies are summed per page.
 *
 * **Counted** as one letter each:
 * - Standard Arabic letters U+0621–U+063A and U+0641–U+064A (incl. hamza U+0621).
 * - Extended Arabic letters U+0671–U+06D3, including wasla alef (U+0671 ٱ) as a full alef.
 * - Arabic letter ae (U+06D5).
 *
 * **Not counted**:
 * - Combining tashkeel U+064B–U+065F and Quranic annotation / waqf marks U+06D6–U+06ED.
 * - Superscript (dagger) alef U+0670 — treated as a vowel mark on the base letter.
 * - Small high signs U+06DF–U+06E4 (e.g. U+06E1 ۡ) — pronunciation hints, not rasm glyphs.
 * - Tatweel U+0640, all whitespace, digits, and bidi marks.
 *
 * Page totals are precomputed in [MushafPageLetterCountsData] using this function.
 */
object MushafArabicLetterCounter {
    private val combiningMarks: IntRange = 0x064B..0x065F
    private val quranicAnnotationMarks: IntRange = 0x06D6..0x06ED
    private val smallHighSigns: IntRange = 0x06DF..0x06E4

    fun countLetters(text: String): Int {
        var total = 0
        for (ch in text) {
            if (countsAsArabicLetter(ch.code)) total++
        }
        return total
    }

    internal fun countsAsArabicLetter(codePoint: Int): Boolean {
        if (codePoint in combiningMarks || codePoint in quranicAnnotationMarks) return false
        if (codePoint in smallHighSigns) return false
        when (codePoint) {
            0x0640, // tatweel
            0x0670, // superscript alef
            0x200F,
            0x200E,
            -> return false
        }
        val ch = codePoint.toChar()
        if (ch.isWhitespace()) return false
        if (codePoint in 0x0660..0x0669 || codePoint in 0x06F0..0x06F9) return false
        if (codePoint in 0x0621..0x063A) return true
        if (codePoint in 0x0641..0x064A) return true
        if (codePoint in 0x0671..0x06D3) return true
        if (codePoint == 0x06D5) return true
        return false
    }
}
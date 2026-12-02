package tools.mo3ta.salo.data.quran

/** Last page the on-device Mushaf showed. Null when this platform has no reader, or it was never opened. */
fun interface MushafLastPageReader {
    fun lastOpenedPage(): Int?
}

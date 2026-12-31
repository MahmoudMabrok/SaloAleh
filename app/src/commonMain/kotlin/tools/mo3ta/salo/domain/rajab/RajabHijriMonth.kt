package tools.mo3ta.salo.domain.rajab

/** Hijri month bucket for private sadaqa totals (day ignored). */
data class RajabHijriMonth(val year: Int, val month: Int) {
    init {
        require(year > 0)
        require(month in 1..12)
    }
}
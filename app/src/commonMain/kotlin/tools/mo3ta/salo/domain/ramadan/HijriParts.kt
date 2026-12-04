package tools.mo3ta.salo.domain.ramadan

data class HijriParts(
    val year: Int,
    val month: Int,
    val day: Int,
) {
    init {
        require(year > 0)
        require(month in 1..12)
        require(day >= 1)
    }
}

/** Ramadan is the 9th hijri month. Shawwal is the 10th. */
const val HIJRI_MONTH_SHABAN = 8
const val HIJRI_MONTH_RAMADAN = 9
const val HIJRI_MONTH_SHAWWAL = 10
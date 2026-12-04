package tools.mo3ta.salo.ramadanprep

data class HijriDateParts(
    val month: Int,
    val day: Int,
)

/** Today's date in the Umm al-Qura Islamic calendar (device local zone). */
expect fun todayHijriDate(): HijriDateParts
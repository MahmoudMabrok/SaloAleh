package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

enum class RamadanRemoteWindowMode {
    Off,
    Manual,
    ;

    companion object {
        fun fromWire(raw: String?): RamadanRemoteWindowMode =
            if (raw == "manual") Manual else Off
    }
}

data class RamadanRemoteConfig(
    val windowMode: RamadanRemoteWindowMode = RamadanRemoteWindowMode.Off,
    val manualStart: LocalDate? = null,
    val manualEnd: LocalDate? = null,
    val communityCounterEnabled: Boolean = false,
) {
    fun manualWindow(): Pair<LocalDate, LocalDate>? {
        if (windowMode != RamadanRemoteWindowMode.Manual) return null
        val start = manualStart ?: return null
        val end = manualEnd ?: return null
        if (end < start) return null
        return start to end
    }
}

fun mergeRemoteRamadanWindow(
    hijriWindow: RamadanWindow?,
    remote: RamadanRemoteConfig,
): RamadanWindow? {
    val base = hijriWindow ?: return null
    val manual = remote.manualWindow() ?: return base
    val (start, end) = manual
    val length = start.daysUntil(end) + 1
    if (length <= 0) return base
    val eidStart = end.plus(DatePeriod(days = 1))
    val eidEnd = eidStart.plus(DatePeriod(days = 1))
    return RamadanWindow(
        hijriYear = base.hijriYear,
        officialStart = start,
        adjustedStart = start,
        length = length,
        adjustedEnd = end,
        eidStart = eidStart,
        eidEnd = eidEnd,
    )
}

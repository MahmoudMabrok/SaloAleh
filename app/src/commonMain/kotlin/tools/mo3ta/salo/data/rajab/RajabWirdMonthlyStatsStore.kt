package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.Settings
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.domain.rajab.RajabPrepMonth
import tools.mo3ta.salo.domain.rajab.RajabPrepWirdCatalog
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.cairoDateInHijriMonth
import tools.mo3ta.salo.domain.rajab.hijriMonthKey
import tools.mo3ta.salo.domain.rajab.longestStreakInMonth
import tools.mo3ta.salo.domain.rajab.longestStreakOverallInMonth
import tools.mo3ta.salo.domain.rajab.parseHijriMonthKey
import tools.mo3ta.salo.domain.rajab.RajabPrepMonthStatsSnapshot
import tools.mo3ta.salo.domain.rajab.RajabWirdMonthLineStats
import tools.mo3ta.salo.domain.rajab.RajabPrepPrivateMonthTotals
import tools.mo3ta.salo.domain.rajab.daysInHijriMonth
import tools.mo3ta.salo.domain.rajab.unionDaysActiveInMonth
import tools.mo3ta.salo.data.quran.HijriMonthDistinctMushafPagesStore
import tools.mo3ta.salo.platform.HijriCalendarPlatform

/** Local per-Hijri-month, per-wird completion day ledger (never decremented). */
class RajabWirdMonthlyStatsStore(
    private val settings: Settings,
    private val attestationStore: RajabWirdAttestationStore,
    private val privateMonthTotals: RajabPrepPrivateMonthTotals,
    private val hijriMonthDistinctPages: HijriMonthDistinctMushafPagesStore,
) {
    private var backfillDone = false

    fun recordCompletion(cairoDate: LocalDate, wirdId: RajabWirdId): Boolean {
        val hijri = HijriCalendarPlatform.gregorianToHijri(cairoDate)
        val monthKey = hijriMonthKey(hijri)
        val dates = loadDates(monthKey, wirdId).toMutableSet()
        val added = dates.add(cairoDate)
        if (added) {
            saveDates(monthKey, wirdId, dates)
        }
        return added
    }

    fun snapshot(hijriMonthKey: String): RajabPrepMonthStatsSnapshot? {
        ensureBackfillOnce()
        val (year, month) = parseHijriMonthKey(hijriMonthKey) ?: return null
        val perWirdDates = RajabPrepWirdCatalog.certificateWirdIds.associateWith { id ->
            loadDates(hijriMonthKey, id)
                .filter { cairoDateInHijriMonth(it, year, month) }
                .toSet()
        }
        val perWird = RajabPrepWirdCatalog.certificateWirdIds.map { id ->
            val dates = perWirdDates.getValue(id)
            val floor = restoredFloor(hijriMonthKey, id)
            val completionDays = maxOf(dates.size, floor)
            RajabWirdMonthLineStats(
                wirdId = id,
                completionDays = completionDays,
                longestStreak = longestStreakInMonth(dates, year, month),
                distinctMushafPages = if (id == RajabWirdId.KhatmaWird) {
                    hijriMonthDistinctPages.distinctCount(hijriMonthKey)
                } else {
                    0
                },
            )
        }
        val daysActive = unionDaysActiveInMonth(perWirdDates, year, month)
        return RajabPrepMonthStatsSnapshot(
            hijriMonthKey = hijriMonthKey,
            hijriYear = year,
            hijriMonth = month,
            monthDays = daysInHijriMonth(year, month),
            perWird = perWird,
            daysActive = daysActive,
            longestStreakOverall = longestStreakOverallInMonth(perWirdDates, year, month),
            sadaqaMonthlyTotal = privateMonthTotals.monthlySadaqaTotal(hijriMonthKey),
        )
    }

    /**
     * Merges anonymous counts from `rajab/monthly/{hijriMonthKey}.json` after reinstall.
     * Does not invent calendar days — only raises displayed totals when local history is empty.
     */
    fun mergeRestoredFloors(hijriMonthKey: String, floors: Map<String, Int>) {
        if (floors.isEmpty()) return
        for ((rtdbType, count) in floors) {
            if (count <= 0) continue
            val wirdId = RajabWirdId.fromRtdbType(rtdbType) ?: continue
            val current = restoredFloor(hijriMonthKey, wirdId)
            if (count > current) {
                settings.putInt(restoredFloorKey(hijriMonthKey, wirdId), count)
            }
        }
    }

    private fun ensureBackfillOnce() {
        if (backfillDone) return
        backfillDone = true
        backfillTodayFromAttestation()
    }

    private fun backfillTodayFromAttestation() {
        val today = Clock.System.todayIn(TimeZone.of("Africa/Cairo"))
        val hijri = HijriCalendarPlatform.gregorianToHijri(today)
        val monthKey = hijriMonthKey(hijri)
        val prepMonth = when (hijri.month) {
            7 -> RajabPrepMonth.Rajab
            8 -> RajabPrepMonth.Shaban
            else -> return
        }
        for (wirdId in RajabPrepWirdCatalog.certificateWirdIds) {
            if (attestationStore.isAttested(today, wirdId, prepMonth)) {
                recordCompletion(today, wirdId)
            }
        }
    }

    private fun loadDates(monthKey: String, wirdId: RajabWirdId): Set<LocalDate> {
        val raw = settings.getStringOrNull(datesKey(monthKey, wirdId)).orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(',')
            .mapNotNull { token ->
                runCatching { LocalDate.parse(token.trim()) }.getOrNull()
            }
            .toSet()
    }

    private fun saveDates(monthKey: String, wirdId: RajabWirdId, dates: Set<LocalDate>) {
        val serialized = dates
            .sortedBy { it.toEpochDays() }
            .joinToString(",") { it.toString() }
        settings.putString(datesKey(monthKey, wirdId), serialized)
    }

    private fun restoredFloor(monthKey: String, wirdId: RajabWirdId): Int =
        settings.getIntOrNull(restoredFloorKey(monthKey, wirdId)) ?: 0

    private fun datesKey(monthKey: String, wirdId: RajabWirdId) =
        "prep_month_wird_days_${monthKey}_${wirdId.wire}"

    private fun restoredFloorKey(monthKey: String, wirdId: RajabWirdId) =
        "prep_month_wird_floor_${monthKey}_${wirdId.wire}"
}
package tools.mo3ta.salo.domain.rajab

/**
 * Central list of wird types that appear on the month certificate and in monthly stats.
 * New [RajabWirdId] enum entries are picked up automatically; parallel work can extend via
 * [RajabPrepPrivateMonthTotals] without changing this list.
 */
object RajabPrepWirdCatalog {
  /**
   * Daily wird rows on «شهادة الشهر». When «قيام الليل» lands as a new [RajabWirdId], it appears
   * here with no further change.
   */
  val certificateWirdIds: List<RajabWirdId>
    get() = RajabWirdId.entries
}

/**
 * Private month totals (e.g. sadaqa amount) stored only on device. Wire the parallel PR’s store
 * through Koin when `monthlySadaqaTotal(hijriMonthKey)` is available on main.
 */
fun interface RajabPrepPrivateMonthTotals {
  fun monthlySadaqaTotal(hijriMonthKey: String): Long
}

class EmptyRajabPrepPrivateMonthTotals : RajabPrepPrivateMonthTotals {
  override fun monthlySadaqaTotal(hijriMonthKey: String): Long = 0L
}
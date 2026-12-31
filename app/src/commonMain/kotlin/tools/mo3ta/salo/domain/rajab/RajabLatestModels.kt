package tools.mo3ta.salo.domain.rajab

data class RajabSadaqaCommunityTotals(
    val todayAmount: Long = 0,
    val monthAmount: Long = 0,
    val todayDonors: Int = 0,
    val monthDonors: Int = 0,
)

data class RajabLatestCounts(
    val khatmaWird: Int = 0,
    val baqara: Int = 0,
    val salawat1000: Int = 0,
    val adhkarSabah: Int = 0,
    val adhkarMasa: Int = 0,
    val sadaqah: Int = 0,
    val silatRahim: Int = 0,
    val qiyamLayl: Int = 0,
)

/** Published `rajab/latest.json` (mo3ta.top static mirror of GitHub Pages). */
data class RajabLatestSnapshot(
    val generatedAt: String = "",
    val cairoDate: String = "",
    val counts: RajabLatestCounts = RajabLatestCounts(),
    val finishers: RajabFinishersSnapshot = RajabFinishersSnapshot(),
    val sadaqaCommunity: RajabSadaqaCommunityTotals = RajabSadaqaCommunityTotals(),
) {
    fun countFor(wirdId: RajabWirdId): Int = when (wirdId) {
        RajabWirdId.KhatmaWird -> counts.khatmaWird
        RajabWirdId.AlBaqara -> counts.baqara
        RajabWirdId.Salawat1000 -> counts.salawat1000
        RajabWirdId.AdhkarMorning -> counts.adhkarSabah
        RajabWirdId.AdhkarEvening -> counts.adhkarMasa
        RajabWirdId.Sadaqah -> counts.sadaqah
        RajabWirdId.SilatRahim -> counts.silatRahim
        RajabWirdId.QiyamLayl -> counts.qiyamLayl
    }
}

enum class RajabLatestSource {
    REMOTE,
    CACHE,
    EMPTY,
}
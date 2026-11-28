package tools.mo3ta.salo.domain

/**
 * أهل الفضل — public referral leaderboard published as a JSON snapshot by the
 * "Ahl Al-Fadl Snapshot" / "Update Referral Stats" workflows and served from
 * GitHub Pages (same pattern as أهل الذكر). Identity is limited to a short
 * public id, nickname, and coarse country code; counts come from existing
 * referral trees (`users/{uid}/referrals` + referred `allTimeTotal`).
 */

/** One published referrer: short public id, display name, country, referred people, their salawat sum. */
data class AhlAlfadlEntry(
    val id: String,
    val name: String,
    val referralCount: Int,
    val salawatTotal: Long,
    val countryCode: String = "",
)

/** A parsed snapshot: which Cairo day it covers and the ranked referrer list. */
data class AhlAlfadlSnapshot(
    val generatedAt: String,
    val date: String,
    val referrers: List<AhlAlfadlEntry>,
)

/** Where the loaded snapshot came from — drives the stale-data notice in the UI. */
enum class AhlAlfadlSource { REMOTE, CACHE, EMPTY }

/**
 * Sort key for أهل الفضل rows: referred-people count desc, then referred salawat
 * total desc, then public id asc. Pure so unit tests cover it without Firebase.
 */
fun compareAhlAlfadlEntries(a: AhlAlfadlEntry, b: AhlAlfadlEntry): Int {
    val byCount = b.referralCount.compareTo(a.referralCount)
    if (byCount != 0) return byCount
    val bySalawat = b.salawatTotal.compareTo(a.salawatTotal)
    if (bySalawat != 0) return bySalawat
    return a.id.compareTo(b.id)
}

fun sortAhlAlfadlEntries(entries: List<AhlAlfadlEntry>): List<AhlAlfadlEntry> =
    entries.sortedWith(::compareAhlAlfadlEntries)

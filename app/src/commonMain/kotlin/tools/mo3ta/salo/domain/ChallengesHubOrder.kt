package tools.mo3ta.salo.domain

/** Stable ids for every row on the challenges hub reorder screen and in saved order. */
object ChallengesHubOrderIds {
    const val QURAN = "quran"
    const val ALBAQARA = "albaqara"

    val defaultOrder: List<String> = listOf(
        QURAN,
        ALBAQARA,
        ChallengeType.GHARS.id,
        ChallengeType.ZABAD.id,
        ChallengeType.ALF_HASANA.id,
        ChallengeType.KALIMAT.id,
        ChallengeType.BAQIYAT.id,
        ChallengeType.DHIKR.id,
        ChallengeType.HAWQALA.id,
        ChallengeType.ISTIGHFAR.id,
    )

    val validIds: Set<String> = defaultOrder.toSet()

    val quranSectionIds: Set<String> = setOf(QURAN, ALBAQARA)

    val tasbihIds: Set<String> = setOf(
        ChallengeType.GHARS.id,
        ChallengeType.ZABAD.id,
        ChallengeType.ALF_HASANA.id,
        ChallengeType.KALIMAT.id,
        ChallengeType.BAQIYAT.id,
    )

    val tahleelIds: Set<String> = setOf(
        ChallengeType.DHIKR.id,
        ChallengeType.HAWQALA.id,
        ChallengeType.ISTIGHFAR.id,
    )

    val dhikrGridIds: Set<String> = tasbihIds + tahleelIds
}

/**
 * Merges a persisted order with [defaultOrder]: unknown ids are dropped; ids missing from the
 * saved list are appended at the end in default order.
 */
fun mergeChallengeHubOrder(
    saved: List<String>,
    defaultOrder: List<String> = ChallengesHubOrderIds.defaultOrder,
): List<String> {
    val allowed = defaultOrder.toSet()
    val result = saved.filter { it in allowed }.toMutableList()
    val present = result.toSet()
    for (id in defaultOrder) {
        if (id !in present) {
            result += id
        }
    }
    return result
}

fun sortByHubOrder(hubOrder: List<String>, ids: List<String>): List<String> {
    val index = hubOrder.withIndex().associate { (i, id) -> id to i }
    return ids.sortedWith(compareBy({ index[it] ?: Int.MAX_VALUE }, { hubOrder.indexOf(it) }))
}
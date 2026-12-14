package tools.mo3ta.salo.domain.rajab

data class RajabFinisher(
    val name: String,
    val country: String,
)

data class RajabFinishersSnapshot(
    val byType: Map<RajabWirdId, List<RajabFinisher>> = emptyMap(),
) {
    fun forWird(wirdId: RajabWirdId): List<RajabFinisher> = byType[wirdId].orEmpty()
}

object RajabFinisherSummary {
    const val COMPACT_NAME_CAP = 2

    /**
     * Builds the inline name+flag segment (no prefix / no "others" suffix).
     * Example: «محمود 🇪🇬، أحمد 🇸🇦»
     */
    fun compactNames(finishers: List<RajabFinisher>, flagFor: (String) -> String): String {
        if (finishers.isEmpty()) return ""
        val shown = finishers.take(COMPACT_NAME_CAP)
        return shown.joinToString("، ") { "${it.name.trim()} ${flagFor(it.country)}" }
    }

    fun othersCount(finishers: List<RajabFinisher>): Int =
        (finishers.size - COMPACT_NAME_CAP).coerceAtLeast(0)
}
package tools.mo3ta.salo.domain

data class RoundResultsTopEntry(
    val rank: Int,
    val name: String,
    val countryCode: String = "",
    val total: Int? = null,
    val scoreMasked: Boolean = false,
)

/** Published summary of a closed weekly round (round-results/latest.json). */
data class RoundResultsSnapshot(
    val round: String,
    val closedAt: String = "",
    val roundTotal: Int = 0,
    val playerCount: Int = 0,
    val top10: List<RoundResultsTopEntry> = emptyList(),
)
package tools.mo3ta.salo.domain.rajab

/** Maps `latest.json` finisher keys to [RajabWirdId]. */
fun rajabWirdIdFromLatestFinisherKey(key: String): RajabWirdId? = when (key) {
    RajabCompletionTypes.KHATMA_WIRD -> RajabWirdId.KhatmaWird
    RajabCompletionTypes.BAQARA -> RajabWirdId.AlBaqara
    RajabCompletionTypes.SALAWAT_1000 -> RajabWirdId.Salawat1000
    RajabCompletionTypes.ADHKAR_SABAH -> RajabWirdId.AdhkarMorning
    RajabCompletionTypes.ADHKAR_MASA -> RajabWirdId.AdhkarEvening
    else -> RajabWirdId.fromRtdbType(key)
}

fun Map<String, List<RajabFinisher>>.toFinishersSnapshot(): RajabFinishersSnapshot {
    val byWird = mapNotNull { (key, list) ->
        val id = rajabWirdIdFromLatestFinisherKey(key) ?: return@mapNotNull null
        val cleaned = list.mapNotNull { row ->
            val name = row.name.trim()
            if (name.isEmpty()) return@mapNotNull null
            RajabFinisher(name = name, country = row.country.trim().uppercase())
        }
        if (cleaned.isEmpty()) return@mapNotNull null
        id to cleaned
    }.toMap()
    return RajabFinishersSnapshot(byType = byWird)
}
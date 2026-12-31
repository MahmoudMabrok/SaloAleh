package tools.mo3ta.salo.data.rajab

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import tools.mo3ta.salo.domain.rajab.RajabCompletionTypes
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.RajabFinisher
import tools.mo3ta.salo.domain.rajab.RajabLatestCounts
import tools.mo3ta.salo.domain.rajab.RajabLatestSnapshot
import tools.mo3ta.salo.domain.rajab.RajabSadaqaCommunityTotals
import tools.mo3ta.salo.domain.rajab.toFinishersSnapshot

/** Published hourly snapshot — committed to main by `rajab-hourly.yml`. */
const val RAJAB_LATEST_URL = "https://mo3ta.top/SaloAleh/rajab/latest.json"

internal val RAJAB_LATEST_JSON = Json { ignoreUnknownKeys = true }

interface RajabLatestRemote {
    suspend fun fetchLatest(): RajabLatestSnapshot
}

@Serializable
internal data class RajabLatestCountsDto(
    val khatmaWird: Int = 0,
    val baqara: Int = 0,
    val salawat1000: Int = 0,
    val adhkarSabah: Int = 0,
    val adhkarMasa: Int = 0,
    val sadaqah: Int = 0,
    val silatRahim: Int = 0,
    val qiyamLayl: Int = 0,
) {
    fun toDomain() = RajabLatestCounts(
        khatmaWird = khatmaWird.coerceAtLeast(0),
        baqara = baqara.coerceAtLeast(0),
        salawat1000 = salawat1000.coerceAtLeast(0),
        adhkarSabah = adhkarSabah.coerceAtLeast(0),
        adhkarMasa = adhkarMasa.coerceAtLeast(0),
        sadaqah = sadaqah.coerceAtLeast(0),
        silatRahim = silatRahim.coerceAtLeast(0),
        qiyamLayl = qiyamLayl.coerceAtLeast(0),
    )
}

@Serializable
internal data class RajabSadaqaCommunityTotalsDto(
    val todayAmount: Long = 0,
    val monthAmount: Long = 0,
    val todayDonors: Int = 0,
    val monthDonors: Int = 0,
) {
    fun toDomain() = RajabSadaqaCommunityTotals(
        todayAmount = todayAmount.coerceAtLeast(0),
        monthAmount = monthAmount.coerceAtLeast(0),
        todayDonors = todayDonors.coerceAtLeast(0),
        monthDonors = monthDonors.coerceAtLeast(0),
    )
}

@Serializable
internal data class RajabFinisherDto(
    val name: String = "",
    val country: String = "",
)

@Serializable
internal data class RajabLatestSnapshotDto(
    val generatedAt: String = "",
    val cairoDate: String = "",
    val counts: RajabLatestCountsDto = RajabLatestCountsDto(),
    val finishers: Map<String, List<RajabFinisherDto>>? = null,
    val khatmaFinishers: List<RajabFinisherDto>? = null,
    val sadaqaCommunity: RajabSadaqaCommunityTotalsDto? = null,
) {
    fun toDomain(): RajabLatestSnapshot {
        val finisherMap = buildMap {
            finishers?.forEach { (type, rows) ->
                put(
                    type,
                    rows.map { RajabFinisher(name = it.name, country = it.country) },
                )
            }
            val legacy = khatmaFinishers
            if (legacy != null && !containsKey(RajabCompletionTypes.KHATMA_WIRD)) {
                put(
                    RajabCompletionTypes.KHATMA_WIRD,
                    legacy.map { RajabFinisher(name = it.name, country = it.country) },
                )
            }
        }
        return RajabLatestSnapshot(
            generatedAt = generatedAt,
            cairoDate = cairoDate,
            counts = counts.toDomain(),
            finishers = finisherMap.toFinishersSnapshot(),
            sadaqaCommunity = sadaqaCommunity?.toDomain() ?: RajabSadaqaCommunityTotals(),
        )
    }
}

internal fun RajabLatestSnapshot.toDto(): RajabLatestSnapshotDto {
    val finishersDto = RajabWirdId.entries.associate { wird ->
        val key = wird.rtdbType
        key to finishers.forWird(wird).map { RajabFinisherDto(name = it.name, country = it.country) }
    }.filterValues { it.isNotEmpty() }
    val legacyKhatma = finishers.forWird(RajabWirdId.KhatmaWird).map {
        RajabFinisherDto(name = it.name, country = it.country)
    }
    return RajabLatestSnapshotDto(
        generatedAt = generatedAt,
        cairoDate = cairoDate,
        counts = RajabLatestCountsDto(
            khatmaWird = counts.khatmaWird,
            baqara = counts.baqara,
            salawat1000 = counts.salawat1000,
            adhkarSabah = counts.adhkarSabah,
            adhkarMasa = counts.adhkarMasa,
            sadaqah = counts.sadaqah,
            silatRahim = counts.silatRahim,
            qiyamLayl = counts.qiyamLayl,
        ),
        finishers = finishersDto,
        khatmaFinishers = legacyKhatma,
        sadaqaCommunity = RajabSadaqaCommunityTotalsDto(
            todayAmount = sadaqaCommunity.todayAmount,
            monthAmount = sadaqaCommunity.monthAmount,
            todayDonors = sadaqaCommunity.todayDonors,
            monthDonors = sadaqaCommunity.monthDonors,
        ),
    )
}

class RajabLatestRemoteDataSource(private val client: HttpClient) : RajabLatestRemote {
    override suspend fun fetchLatest(): RajabLatestSnapshot {
        val response = client.get(RAJAB_LATEST_URL)
        if (response.status.value !in 200..299) {
            throw RajabLatestException("rajab/latest fetch returned HTTP ${response.status.value}")
        }
        val text = response.bodyAsText()
        return RAJAB_LATEST_JSON.decodeFromString<RajabLatestSnapshotDto>(text).toDomain()
    }
}

class RajabLatestException(message: String) : Exception(message)
package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.Settings
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.rajab.RajabPrepMonth
import tools.mo3ta.salo.domain.rajab.RajabWirdId

/** Local «شهدت بإتمام الورد» flag and one-shot community publish per Cairo day. */
class RajabWirdAttestationStore(private val settings: Settings) {

    fun isAttested(today: LocalDate, wirdId: RajabWirdId, prepMonth: RajabPrepMonth): Boolean =
        settings.getStringOrNull(attestKey(wirdId, prepMonth)) == today.toString()

    fun attest(today: LocalDate, wirdId: RajabWirdId, prepMonth: RajabPrepMonth) {
        settings.putString(attestKey(wirdId, prepMonth), today.toString())
    }

    fun communityPosted(today: LocalDate, wirdId: RajabWirdId, prepMonth: RajabPrepMonth): Boolean =
        settings.getStringOrNull(communityKey(wirdId, prepMonth)) == today.toString()

    fun markCommunityPosted(today: LocalDate, wirdId: RajabWirdId, prepMonth: RajabPrepMonth) {
        settings.putString(communityKey(wirdId, prepMonth), today.toString())
    }

    private fun attestKey(id: RajabWirdId, prepMonth: RajabPrepMonth) = when (prepMonth) {
        RajabPrepMonth.Rajab -> "rajab_wird_attest_${id.wire}"
        RajabPrepMonth.Shaban -> "shaban_wird_attest_${id.wire}"
    }

    private fun communityKey(id: RajabWirdId, prepMonth: RajabPrepMonth) = when (prepMonth) {
        RajabPrepMonth.Rajab -> "rajab_wird_community_${id.wire}"
        RajabPrepMonth.Shaban -> "shaban_wird_community_${id.wire}"
    }
}
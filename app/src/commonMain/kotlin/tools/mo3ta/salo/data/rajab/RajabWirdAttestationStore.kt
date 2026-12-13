package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.Settings
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.rajab.RajabWirdId

/** Local «شهدت بإتمام الورد» flag and one-shot community publish per Cairo day. */
class RajabWirdAttestationStore(private val settings: Settings) {

    fun isAttested(today: LocalDate, wirdId: RajabWirdId): Boolean =
        settings.getStringOrNull(attestKey(wirdId)) == today.toString()

    fun attest(today: LocalDate, wirdId: RajabWirdId) {
        settings.putString(attestKey(wirdId), today.toString())
    }

    fun communityPosted(today: LocalDate, wirdId: RajabWirdId): Boolean =
        settings.getStringOrNull(communityKey(wirdId)) == today.toString()

    fun markCommunityPosted(today: LocalDate, wirdId: RajabWirdId) {
        settings.putString(communityKey(wirdId), today.toString())
    }

    private fun attestKey(id: RajabWirdId) = "rajab_wird_attest_${id.wire}"
    private fun communityKey(id: RajabWirdId) = "rajab_wird_community_${id.wire}"
}
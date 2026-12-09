package tools.mo3ta.salo.data.engagement

import com.russhwolf.settings.Settings
import tools.mo3ta.salo.presentation.ChallengesOverallTotals
import tools.mo3ta.salo.presentation.ChallengesTotals

/**
 * Last successfully loaded community aggregates for the Challenges hub (RTDB totals).
 * Lets the grid show cached values offline instead of implying zero participation.
 */
class ChallengesHubCommunityCache(private val settings: Settings) {

    fun loadToday(dateKey: String): ChallengesTotals? {
        if (settings.getStringOrNull(KEY_TODAY_DATE) != dateKey) return null
        return ChallengesTotals(
            dhikr = settings.getInt(prefixToday("dhikr"), 0),
            baqiyat = settings.getInt(prefixToday("baqiyat"), 0),
            istighfar = settings.getInt(prefixToday("istighfar"), 0),
            zabad = settings.getInt(prefixToday("zabad"), 0),
            ghars = settings.getInt(prefixToday("ghars"), 0),
            quran = settings.getInt(prefixToday("quran"), 0),
            albaqara = settings.getInt(prefixToday("albaqara"), 0),
            alfHasana = settings.getInt(prefixToday("alf_hasana"), 0),
            kalimat = settings.getInt(prefixToday("kalimat"), 0),
            hawqala = settings.getInt(prefixToday("hawqala"), 0),
        )
    }

    fun loadOverall(): ChallengesOverallTotals? {
        if (!settings.getBoolean(KEY_OVERALL_SAVED, false)) return null
        return ChallengesOverallTotals(
            dhikr = settings.getInt(prefixOverall("dhikr"), 0),
            baqiyat = settings.getInt(prefixOverall("baqiyat"), 0),
            istighfar = settings.getInt(prefixOverall("istighfar"), 0),
            zabad = settings.getInt(prefixOverall("zabad"), 0),
            ghars = settings.getInt(prefixOverall("ghars"), 0),
            quran = settings.getInt(prefixOverall("quran"), 0),
            albaqara = settings.getInt(prefixOverall("albaqara"), 0),
            alfHasana = settings.getInt(prefixOverall("alf_hasana"), 0),
            kalimat = settings.getInt(prefixOverall("kalimat"), 0),
            hawqala = settings.getInt(prefixOverall("hawqala"), 0),
        )
    }

    fun saveToday(dateKey: String, totals: ChallengesTotals) {
        settings.putString(KEY_TODAY_DATE, dateKey)
        settings.putInt(prefixToday("dhikr"), totals.dhikr)
        settings.putInt(prefixToday("baqiyat"), totals.baqiyat)
        settings.putInt(prefixToday("istighfar"), totals.istighfar)
        settings.putInt(prefixToday("zabad"), totals.zabad)
        settings.putInt(prefixToday("ghars"), totals.ghars)
        settings.putInt(prefixToday("quran"), totals.quran)
        settings.putInt(prefixToday("albaqara"), totals.albaqara)
        settings.putInt(prefixToday("alf_hasana"), totals.alfHasana)
        settings.putInt(prefixToday("kalimat"), totals.kalimat)
        settings.putInt(prefixToday("hawqala"), totals.hawqala)
    }

    fun saveOverall(overall: ChallengesOverallTotals) {
        settings.putBoolean(KEY_OVERALL_SAVED, true)
        settings.putInt(prefixOverall("dhikr"), overall.dhikr)
        settings.putInt(prefixOverall("baqiyat"), overall.baqiyat)
        settings.putInt(prefixOverall("istighfar"), overall.istighfar)
        settings.putInt(prefixOverall("zabad"), overall.zabad)
        settings.putInt(prefixOverall("ghars"), overall.ghars)
        settings.putInt(prefixOverall("quran"), overall.quran)
        settings.putInt(prefixOverall("albaqara"), overall.albaqara)
        settings.putInt(prefixOverall("alf_hasana"), overall.alfHasana)
        settings.putInt(prefixOverall("kalimat"), overall.kalimat)
        settings.putInt(prefixOverall("hawqala"), overall.hawqala)
    }

    private fun prefixToday(id: String) = "hub_comm_today_$id"
    private fun prefixOverall(id: String) = "hub_comm_all_$id"

    private companion object {
        const val KEY_TODAY_DATE = "hub_comm_today_date"
        const val KEY_OVERALL_SAVED = "hub_comm_overall_saved"
    }
}
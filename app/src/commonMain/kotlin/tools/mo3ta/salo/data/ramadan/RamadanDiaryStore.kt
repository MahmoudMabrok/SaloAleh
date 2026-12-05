package tools.mo3ta.salo.data.ramadan

import com.russhwolf.settings.Settings
import kotlinx.datetime.LocalDate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import tools.mo3ta.salo.domain.ramadan.RAMADAN_DEFAULT_CITY_ID
import tools.mo3ta.salo.domain.ramadan.RamadanDebugOverride
import tools.mo3ta.salo.domain.ramadan.RamadanRemoteConfig
import tools.mo3ta.salo.domain.ramadan.RamadanRemoteWindowMode
import tools.mo3ta.salo.domain.ramadan.RamadanSuhoorLeadMinutes
import tools.mo3ta.salo.domain.ramadan.RamadanYearSummary
import tools.mo3ta.salo.domain.ramadan.RamadanExtraDeed
import tools.mo3ta.salo.domain.ramadan.RamadanCoreDeed
import tools.mo3ta.salo.domain.ramadan.RamadanStreakState
import tools.mo3ta.salo.domain.ramadan.advanceRamadanStreak
import tools.mo3ta.salo.domain.ramadan.ramadanCountsForStreak
import tools.mo3ta.salo.domain.ramadan.ramadanScoreFromMask

/**
 * Local-only Ramadan diary persistence. Keys prefixed with `ramadan_`.
 */
class RamadanDiaryStore(private val settings: Settings) {

    fun startOffsetDays(): Int = settings.getInt(KEY_START_OFFSET, 0).coerceIn(-3, 3)

    fun setStartOffsetDays(delta: Int) {
        settings.putInt(KEY_START_OFFSET, delta.coerceIn(-3, 3))
        settings.remove(KEY_EXPLICIT_START)
    }

    fun explicitStart(): LocalDate? = settings.getStringOrNull(KEY_EXPLICIT_START)?.let { LocalDate.parse(it) }

    fun setExplicitStart(date: LocalDate?) {
        if (date == null) {
            settings.remove(KEY_EXPLICIT_START)
        } else {
            settings.putString(KEY_EXPLICIT_START, date.toString())
            settings.putInt(KEY_START_OFFSET, 0)
        }
    }

    fun debugOverride(): RamadanDebugOverride =
        RamadanDebugOverride.entries.getOrElse(settings.getInt(KEY_DEBUG, 0)) { RamadanDebugOverride.None }

    fun setDebugOverride(value: RamadanDebugOverride) {
        settings.putInt(KEY_DEBUG, value.ordinal)
    }

    fun dayMask(dayKey: String): Int = settings.getInt(dayMaskKey(dayKey), 0)

    fun extraMask(dayKey: String): Int = settings.getInt(extraMaskKey(dayKey), 0)

    fun toggleCore(dayKey: String, deed: RamadanCoreDeed): Int {
        val key = dayMaskKey(dayKey)
        val next = settings.getInt(key, 0) xor deed.bit
        settings.putInt(key, next)
        return next
    }

    fun setCore(dayKey: String, deed: RamadanCoreDeed, done: Boolean) {
        val key = dayMaskKey(dayKey)
        var mask = settings.getInt(key, 0)
        mask = if (done) mask or deed.bit else mask and deed.bit.inv()
        settings.putInt(key, mask)
    }

    fun toggleExtra(dayKey: String, deed: RamadanExtraDeed): Int {
        val bit = 1 shl deed.ordinal
        val key = extraMaskKey(dayKey)
        val next = settings.getInt(key, 0) xor bit
        settings.putInt(key, next)
        return next
    }

    fun scoreForDay(dayKey: String): Int = ramadanScoreFromMask(dayMask(dayKey))

    fun historyScore(dayKey: String): Int? =
        if (settings.hasKey(dayMaskKey(dayKey))) scoreForDay(dayKey) else null

    fun streakState(): RamadanStreakState = RamadanStreakState(
        current = settings.getInt(KEY_STREAK_CURRENT, 0),
        longest = settings.getInt(KEY_STREAK_LONGEST, 0),
        lastActiveKey = settings.getStringOrNull(KEY_STREAK_LAST),
    )

    fun recordDayCompletion(dayKey: String, yesterdayKey: String, score: Int) {
        val qualifies = ramadanCountsForStreak(score)
        val next = advanceRamadanStreak(streakState(), dayKey, yesterdayKey, qualifies)
        settings.putInt(KEY_STREAK_CURRENT, next.current)
        settings.putInt(KEY_STREAK_LONGEST, next.longest)
        if (qualifies) {
            settings.putString(KEY_STREAK_LAST, next.lastActiveKey ?: dayKey)
        }
        if (qualifies) {
            val completedDays = settings.getInt(KEY_COMPLETED_DAYS, 0)
            if (!settings.getBoolean(completedFlagKey(dayKey), false)) {
                settings.putBoolean(completedFlagKey(dayKey), true)
                settings.putInt(KEY_COMPLETED_DAYS, completedDays + 1)
            }
        }
        settings.putInt(dayScoreKey(dayKey), score)
    }

    fun completedProgramDays(): Int = settings.getInt(KEY_COMPLETED_DAYS, 0)

    fun charityDays(): Int = settings.getInt(KEY_CHARITY_DAYS, 0)

    fun bumpCharityDay(dayKey: String) {
        if (settings.getBoolean(charityFlagKey(dayKey), false)) return
        settings.putBoolean(charityFlagKey(dayKey), true)
        settings.putInt(KEY_CHARITY_DAYS, charityDays() + 1)
    }

    fun clearCharityDay(dayKey: String) {
        if (!settings.getBoolean(charityFlagKey(dayKey), false)) return
        settings.putBoolean(charityFlagKey(dayKey), false)
        settings.putInt(KEY_CHARITY_DAYS, (charityDays() - 1).coerceAtLeast(0))
    }

    fun startDayPromptShown(): Boolean = settings.getBoolean(KEY_START_PROMPT_SHOWN, false)

    fun markStartDayPromptShown() {
        settings.putBoolean(KEY_START_PROMPT_SHOWN, true)
    }

    fun aggregatePagesRead(): Int = settings.getInt(KEY_PAGES_READ, 0)

    fun addPagesLogged(delta: Int) {
        if (delta <= 0) return
        settings.putInt(KEY_PAGES_READ, aggregatePagesRead() + delta)
    }

    fun khatmaCompletedRamadan(): Boolean = settings.getBoolean(KEY_KHATMA_DONE, false)

    fun setKhatmaCompletedRamadan(done: Boolean) {
        settings.putBoolean(KEY_KHATMA_DONE, done)
    }

    fun salawatMonthTotal(): Long = settings.getLong(KEY_SALAWAT_MONTH, 0L)

    fun setSalawatMonthTotal(value: Long) {
        settings.putLong(KEY_SALAWAT_MONTH, value.coerceAtLeast(0))
    }

    fun remindersEnabled(): Boolean = settings.getBoolean(KEY_REMINDER_MASTER, true)

    fun setRemindersEnabled(value: Boolean) {
        settings.putBoolean(KEY_REMINDER_MASTER, value)
    }

    fun reminderHour(type: RamadanReminderType): Int =
        settings.getInt(reminderHourKey(type), type.defaultHour)

    fun reminderMinute(type: RamadanReminderType): Int =
        settings.getInt(reminderMinuteKey(type), type.defaultMinute)

    fun reminderEnabled(type: RamadanReminderType): Boolean =
        settings.getBoolean(reminderEnabledKey(type), type.defaultOn)

    fun setReminder(type: RamadanReminderType, enabled: Boolean, hour: Int, minute: Int) {
        settings.putBoolean(reminderEnabledKey(type), enabled)
        settings.putInt(reminderHourKey(type), hour.coerceIn(0, 23))
        settings.putInt(reminderMinuteKey(type), minute.coerceIn(0, 59))
    }

    fun prayerCityId(): String = settings.getStringOrNull(KEY_PRAYER_CITY) ?: RAMADAN_DEFAULT_CITY_ID

    fun setPrayerCityId(id: String) {
        settings.putString(KEY_PRAYER_CITY, id)
    }

    fun suhoorLeadMinutes(): Int =
        RamadanSuhoorLeadMinutes.fromStored(settings.getInt(KEY_SUHOOR_LEAD, RamadanSuhoorLeadMinutes.M20.minutes)).minutes

    fun setSuhoorLeadMinutes(minutes: Int) {
        settings.putInt(KEY_SUHOOR_LEAD, RamadanSuhoorLeadMinutes.fromStored(minutes).minutes)
    }

    fun cachedRemoteConfig(): RamadanRemoteConfig {
        val mode = RamadanRemoteWindowMode.fromWire(settings.getStringOrNull(KEY_REMOTE_WINDOW_MODE))
        val start = settings.getStringOrNull(KEY_REMOTE_MANUAL_START)?.let { LocalDate.parse(it) }
        val end = settings.getStringOrNull(KEY_REMOTE_MANUAL_END)?.let { LocalDate.parse(it) }
        val counter = settings.getBoolean(KEY_REMOTE_COUNTER_ENABLED, false)
        return RamadanRemoteConfig(mode, start, end, counter)
    }

    fun saveRemoteConfig(config: RamadanRemoteConfig) {
        settings.putString(KEY_REMOTE_WINDOW_MODE, when (config.windowMode) {
            RamadanRemoteWindowMode.Manual -> "manual"
            RamadanRemoteWindowMode.Off -> "off"
        })
        if (config.manualStart != null) {
            settings.putString(KEY_REMOTE_MANUAL_START, config.manualStart.toString())
        } else {
            settings.remove(KEY_REMOTE_MANUAL_START)
        }
        if (config.manualEnd != null) {
            settings.putString(KEY_REMOTE_MANUAL_END, config.manualEnd.toString())
        } else {
            settings.remove(KEY_REMOTE_MANUAL_END)
        }
        settings.putBoolean(KEY_REMOTE_COUNTER_ENABLED, config.communityCounterEnabled)
    }

    fun communityCounterOptIn(): Boolean = settings.getBoolean(KEY_COMMUNITY_OPT_IN, false)

    fun setCommunityCounterOptIn(value: Boolean) {
        settings.putBoolean(KEY_COMMUNITY_OPT_IN, value)
    }

    fun yearSummaries(): List<RamadanYearSummary> {
        val raw = settings.getStringOrNull(KEY_YEAR_HISTORY).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching { yearJson.decodeFromString<List<RamadanYearSummary>>(raw) }.getOrElse { emptyList() }
    }

    fun appendYearSummary(summary: RamadanYearSummary) {
        val key = "ramadan_year_archived_${summary.hijriYear}"
        if (settings.getBoolean(key, false)) return
        val next = yearSummaries().filter { it.hijriYear != summary.hijriYear } + summary
        settings.putString(KEY_YEAR_HISTORY, yearJson.encodeToString(next.sortedByDescending { it.hijriYear }))
        settings.putBoolean(key, true)
    }

    /** Robolectric screenshots / local UI previews. */
    fun seedPreviewStreak(current: Int, longest: Int) {
        settings.putInt(KEY_STREAK_CURRENT, current)
        settings.putInt(KEY_STREAK_LONGEST, longest)
    }

    fun seedPreviewDayMask(dayKey: String, coreMask: Int, extraMask: Int = 0) {
        settings.putInt(dayMaskKey(dayKey), coreMask)
        settings.putInt(extraMaskKey(dayKey), extraMask)
        settings.putInt(dayScoreKey(dayKey), ramadanScoreFromMask(coreMask))
    }

    private fun dayMaskKey(dayKey: String) = "ramadan_core_$dayKey"
    private fun extraMaskKey(dayKey: String) = "ramadan_extra_$dayKey"
    private fun dayScoreKey(dayKey: String) = "ramadan_score_$dayKey"
    private fun completedFlagKey(dayKey: String) = "ramadan_done_$dayKey"
    private fun charityFlagKey(dayKey: String) = "ramadan_charity_$dayKey"

    private fun reminderEnabledKey(type: RamadanReminderType) = "ramadan_rem_${type.id}_on"
    private fun reminderHourKey(type: RamadanReminderType) = "ramadan_rem_${type.id}_h"
    private fun reminderMinuteKey(type: RamadanReminderType) = "ramadan_rem_${type.id}_m"

    companion object {
        const val KEY_START_OFFSET = "ramadan_start_offset"
        const val KEY_EXPLICIT_START = "ramadan_explicit_start"
        const val KEY_DEBUG = "ramadan_debug_override"
        const val KEY_STREAK_CURRENT = "ramadan_streak_current"
        const val KEY_STREAK_LONGEST = "ramadan_streak_longest"
        const val KEY_STREAK_LAST = "ramadan_streak_last"
        const val KEY_COMPLETED_DAYS = "ramadan_completed_days"
        const val KEY_CHARITY_DAYS = "ramadan_charity_days"
        const val KEY_START_PROMPT_SHOWN = "ramadan_start_prompt_shown"
        const val KEY_PAGES_READ = "ramadan_pages_read"
        const val KEY_KHATMA_DONE = "ramadan_khatma_done"
        const val KEY_SALAWAT_MONTH = "ramadan_salawat_month"
        const val KEY_REMINDER_MASTER = "ramadan_reminders_on"
        const val KEY_PRAYER_CITY = "ramadan_prayer_city"
        const val KEY_SUHOOR_LEAD = "ramadan_suhoor_lead_min"
        const val KEY_REMOTE_WINDOW_MODE = "ramadan_remote_window_mode"
        const val KEY_REMOTE_MANUAL_START = "ramadan_remote_manual_start"
        const val KEY_REMOTE_MANUAL_END = "ramadan_remote_manual_end"
        const val KEY_REMOTE_COUNTER_ENABLED = "ramadan_remote_counter_enabled"
        const val KEY_COMMUNITY_OPT_IN = "ramadan_community_opt_in"
        const val KEY_YEAR_HISTORY = "ramadan_year_history"

        val yearJson = Json { ignoreUnknownKeys = true }
    }
}

enum class RamadanReminderType(
    val id: String,
    val defaultHour: Int,
    val defaultMinute: Int,
    val defaultOn: Boolean,
) {
    Suhoor("suhoor", 4, 35, true),
    Iftar("iftar", 17, 42, true),
    MorningAdhkar("morning", 8, 0, true),
    EveningAdhkar("evening", 17, 0, true),
    Taraweeh("taraweeh", 20, 30, true),
    LastTen("last_ten", 21, 30, true),
    ZakatFitr("zakat_fitr", 10, 0, false),
}
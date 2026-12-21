package tools.mo3ta.salo.data.session

import com.russhwolf.settings.Settings
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.crypto.sha256hex
import tools.mo3ta.salo.domain.MOHAMED_LOVERS_DAILY_PUSH_CAP
import tools.mo3ta.salo.domain.MOHAMED_LOVERS_MANUAL_DAILY_CAP
import tools.mo3ta.salo.domain.MohamedLoversPendingSession
import tools.mo3ta.salo.domain.SalawatDailyCap

class MohamedLoversSessionStore(private val settings: Settings) {

    fun getOrCreateAlias(): String {
        settings.getStringOrNull(KEY_ALIAS)?.takeIf { it.isNotBlank() }?.let { return it }
        val suffix = (1..4).map { ALIAS_CHARS[kotlin.random.Random.nextInt(ALIAS_CHARS.length)] }.joinToString("")
        val alias = "محب محمد $suffix"
        settings.putString(KEY_ALIAS, alias)
        return alias
    }

    fun getPendingSession(roundKey: String): MohamedLoversPendingSession {
        migrateIfNeeded()
        return MohamedLoversPendingSession(
            roundKey = roundKey,
            clickCount = settings.getInt(pendingCountKey(roundKey), 0),
        )
    }

    fun incrementPendingClick(roundKey: String, delta: Int = 1): MohamedLoversPendingSession {
        migrateIfNeeded()
        val key = pendingCountKey(roundKey)
        val updated = settings.getInt(key, 0) + delta.coerceAtLeast(1)
        settings.putInt(key, updated)
        addToPendingIndex(roundKey)
        return MohamedLoversPendingSession(roundKey = roundKey, clickCount = updated)
    }

    fun getAllPendingRounds(): Map<String, Int> {
        migrateIfNeeded()
        return getPendingRoundKeys()
            .associateWith { settings.getInt(pendingCountKey(it), 0) }
            .filter { it.value > 0 }
    }

    fun decrementPendingClick(roundKey: String, delta: Int) {
        val key = pendingCountKey(roundKey)
        val current = settings.getInt(key, 0)
        val remaining = (current - delta).coerceAtLeast(0)
        if (remaining == 0) {
            settings.remove(key)
            val updated = getPendingRoundKeys() - roundKey
            settings.putString(KEY_PENDING_ROUNDS_INDEX, updated.joinToString(","))
        } else {
            settings.putInt(key, remaining)
        }
    }

    fun clearPendingRound(roundKey: String) {
        settings.remove(pendingCountKey(roundKey))
        val updated = getPendingRoundKeys() - roundKey
        settings.putString(KEY_PENDING_ROUNDS_INDEX, updated.joinToString(","))
    }

    fun clearAllPendingRounds() {
        for (roundKey in getPendingRoundKeys()) {
            settings.remove(pendingCountKey(roundKey))
        }
        settings.putString(KEY_PENDING_ROUNDS_INDEX, "")
    }

    private fun migrateIfNeeded() {
        migrateFlushTokenState()
        val oldRoundKey = settings.getStringOrNull(KEY_PENDING_ROUND_LEGACY) ?: return
        val oldCount = settings.getInt(KEY_PENDING_COUNT_LEGACY, 0)
        if (oldCount > 0 && oldRoundKey.isNotBlank()) {
            settings.putInt(pendingCountKey(oldRoundKey), oldCount)
            addToPendingIndex(oldRoundKey)
        }
        settings.remove(KEY_PENDING_ROUND_LEGACY)
        settings.remove(KEY_PENDING_COUNT_LEGACY)
    }

    /**
     * 4.2.1 stored each round's pending count as JSON under `pending_state_<round>` (flush-token
     * work, reverted). Move that count back to `pending_count_<round>` so unsent taps are kept.
     */
    private fun migrateFlushTokenState() {
        for (roundKey in getPendingRoundKeys()) {
            val key = "pending_state_$roundKey"
            val json = settings.getStringOrNull(key) ?: continue
            val count = PENDING_STATE_COUNT.find(json)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            if (count > 0) settings.putInt(pendingCountKey(roundKey), settings.getInt(pendingCountKey(roundKey), 0) + count)
            settings.remove(key)
        }
    }

    private fun getPendingRoundKeys(): Set<String> =
        settings.getStringOrNull(KEY_PENDING_ROUNDS_INDEX)
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()

    private fun addToPendingIndex(roundKey: String) {
        val rounds = getPendingRoundKeys().toMutableSet()
        rounds.add(roundKey)
        settings.putString(KEY_PENDING_ROUNDS_INDEX, rounds.joinToString(","))
    }

    private fun pendingCountKey(roundKey: String) = "pending_count_$roundKey"

    fun getOrSetInstallDate(today: LocalDate): String {
        val stored = settings.getStringOrNull(KEY_INSTALL_DATE)
        if (stored != null) return stored
        val s = today.toString()
        settings.putString(KEY_INSTALL_DATE, s)
        return s
    }

    fun hasExistingUserState(): Boolean =
        listOf(
            KEY_UID,
            KEY_ALIAS,
            KEY_PENDING_ROUNDS_INDEX,
            KEY_PENDING_ROUND_LEGACY,
            KEY_NICKNAME,
            KEY_FCM_TOKEN,
        ).any { settings.hasKey(it) }

    fun getPersonalBestRank(): Int = settings.getInt(KEY_PERSONAL_BEST_RANK, Int.MAX_VALUE)
    fun updatePersonalBestRank(rank: Int) {
        if (rank < getPersonalBestRank()) settings.putInt(KEY_PERSONAL_BEST_RANK, rank)
    }

    fun getLastRoundTaps(): Int = settings.getInt(KEY_LAST_ROUND_TAPS, 0)
    fun saveLastRoundTaps(taps: Int) = settings.putInt(KEY_LAST_ROUND_TAPS, taps)

    /** Last closed-round id for which the user dismissed the published round-results overlay. */
    fun getRoundResultsSeenRound(): String? = settings.getStringOrNull(KEY_ROUND_RESULTS_SEEN)

    fun markRoundResultsSeen(round: String) {
        if (round.isNotBlank()) settings.putString(KEY_ROUND_RESULTS_SEEN, round)
    }

    fun getLastAppliedQrTs(): Long = settings.getLong(KEY_LAST_QR_TS, 0L)
    fun saveLastAppliedQrTs(ts: Long) = settings.putLong(KEY_LAST_QR_TS, ts)

    fun getLastMilestoneLevel(today: String): Int {
        if (settings.getStringOrNull(KEY_LAST_MILESTONE_DATE) != today) return 0
        return settings.getInt(KEY_LAST_MILESTONE_LEVEL, 0)
    }

    fun saveLastMilestoneLevel(today: String, threshold: Int) {
        settings.putString(KEY_LAST_MILESTONE_DATE, today)
        settings.putInt(KEY_LAST_MILESTONE_LEVEL, threshold)
    }

    /**
     * The highest daily-badge threshold that has been *successfully published to the server* today.
     * Kept separate from [getLastMilestoneLevel] (which gates the one-time local celebration): a
     * failed badge publish must not advance this guard, so the write is retried on the next flush.
     */
    fun getLastPublishedBadgeLevel(today: String): Int {
        if (settings.getStringOrNull(KEY_LAST_PUBLISHED_BADGE_DATE) != today) return 0
        return settings.getInt(KEY_LAST_PUBLISHED_BADGE_LEVEL, 0)
    }

    fun saveLastPublishedBadgeLevel(today: String, threshold: Int) {
        settings.putString(KEY_LAST_PUBLISHED_BADGE_DATE, today)
        settings.putInt(KEY_LAST_PUBLISHED_BADGE_LEVEL, threshold)
    }

    fun getLastKnownRank(): Int = settings.getInt(KEY_LAST_KNOWN_RANK, 0)

    fun saveLastKnownRank(rank: Int) = settings.putInt(KEY_LAST_KNOWN_RANK, rank)

    fun getLastSalawatTimestamp(): Long = settings.getLong(KEY_LAST_SALAWAT_TS, 0L)
    fun saveLastSalawatTimestamp(ts: Long) = settings.putLong(KEY_LAST_SALAWAT_TS, ts)

    /**
     * How much more may still be credited to the competition today via manual ("record external")
     * entry — [dailyCap] minus what has already been used this Cairo day. Regular taps are uncapped
     * and do not count against this ledger.
     *
     * [dailyCap] defaults to the permanent [MOHAMED_LOVERS_MANUAL_DAILY_CAP]; callers pass a lower
     * value to apply the gradual new-user ramp (see `SalawatManualCap`).
     */
    fun manualRemainingToday(today: LocalDate, dailyCap: Int = MOHAMED_LOVERS_MANUAL_DAILY_CAP): Int {
        if (settings.getStringOrNull(KEY_MANUAL_DATE) != today.toString()) return dailyCap
        return (dailyCap - settings.getInt(KEY_MANUAL_USED, 0)).coerceAtLeast(0)
    }

    /**
     * Record a manual external entry for [today], clamped so cumulative manual entry never exceeds
     * [dailyCap] for the Cairo day. Returns the amount actually applied (0 once the day's allowance
     * is exhausted). [dailyCap] defaults to the permanent [MOHAMED_LOVERS_MANUAL_DAILY_CAP]; a lower
     * value applies the gradual new-user ramp.
     */
    fun recordManualEntry(today: LocalDate, count: Int, dailyCap: Int = MOHAMED_LOVERS_MANUAL_DAILY_CAP): Int {
        ensureManualToday(today)
        if (count <= 0) return 0
        val used = settings.getInt(KEY_MANUAL_USED, 0)
        val applied = count.coerceAtMost((dailyCap - used).coerceAtLeast(0))
        if (applied > 0) settings.putInt(KEY_MANUAL_USED, used + applied)
        return applied
    }

    /**
     * Refund [count] to today's manual-entry allowance after a correction (subtract), so a
     * corrected over-entry frees the daily allowance to be used again. Floored at 0 — a correction
     * larger than what was entered manually today gives back only what the ledger holds. Returns
     * the amount actually refunded, so the same delta can be mirrored to the server ledger.
     */
    fun refundManualEntry(today: LocalDate, count: Int): Int {
        if (count <= 0) return 0
        ensureManualToday(today)
        val used = settings.getInt(KEY_MANUAL_USED, 0)
        val refunded = count.coerceAtMost(used)
        if (refunded > 0) settings.putInt(KEY_MANUAL_USED, used - refunded)
        return refunded
    }

    /**
     * Reconcile today's manual-entry ledger with [remoteUsed], the server-side mirror read at
     * startup. Takes the **higher** of the two: a fresh install (local 0) adopts the server's
     * record so the daily cap survives a reinstall, while a local entry the server has not yet
     * accepted — or a refund the server already knows about — is never undone by a stale read.
     * Returns the reconciled used amount.
     */
    fun syncManualUsedFromRemote(today: LocalDate, remoteUsed: Int): Int {
        ensureManualToday(today)
        val used = settings.getInt(KEY_MANUAL_USED, 0)
        val reconciled = maxOf(used, remoteUsed.coerceAtLeast(0))
        if (reconciled != used) settings.putInt(KEY_MANUAL_USED, reconciled)
        return reconciled
    }

    private fun ensureManualToday(today: LocalDate) {
        val date = today.toString()
        if (settings.getStringOrNull(KEY_MANUAL_DATE) == date) return
        settings.putString(KEY_MANUAL_DATE, date)
        settings.putInt(KEY_MANUAL_USED, 0)
    }

    // ---- Daily competition push cap ------------------------------------------------------------
    // Everything below tracks how much competition score this device has pushed to Firebase on the
    // current Cairo day, so the push can be clamped to MOHAMED_LOVERS_DAILY_PUSH_CAP. It is a
    // separate ledger from the manual-entry one above: the manual cap limits only the "record
    // external" sheet, while this one is the last gate before *any* competition write.

    /** How much competition score this device has pushed to Firebase on [today] (Cairo). */
    fun dailyPushUsed(today: LocalDate): Int {
        if (settings.getStringOrNull(KEY_PUSH_DATE) != today.toString()) return 0
        return settings.getInt(KEY_PUSH_USED, 0)
    }

    /** How much may still be pushed to the competition on [today] under [dailyCap]. */
    fun dailyPushRemaining(today: LocalDate, dailyCap: Int = MOHAMED_LOVERS_DAILY_PUSH_CAP): Int =
        SalawatDailyCap.remaining(dailyPushUsed(today), dailyCap)

    /** Records [amount] as pushed to Firebase on [today]; returns the new cumulative total. */
    fun recordDailyPush(today: LocalDate, amount: Int): Int {
        ensurePushToday(today)
        if (amount <= 0) return settings.getInt(KEY_PUSH_USED, 0)
        val used = settings.getInt(KEY_PUSH_USED, 0) + amount
        settings.putInt(KEY_PUSH_USED, used)
        return used
    }

    /**
     * Reconcile today's push ledger with [serverDayTotal] — the day total derived from the player
     * node (`totalCount - yesterdayTotalScore`). Uses [SalawatDailyCap.reconcilePushedToday]: a
     * reinstall (local 0) adopts what the server already recorded for the day, a round rollover
     * (server day total zeroed mid-day) keeps the local ledger, and a refreshed
     * [currentYesterdayBaseline] may lower an inflated ledger when the baseline catches up.
     * Returns the reconciled amount.
     */
    fun syncDailyPushFromRemote(
        today: LocalDate,
        serverDayTotal: Int,
        previousYesterdayBaseline: Int? = null,
        currentYesterdayBaseline: Int,
    ): Int {
        ensurePushToday(today)
        val used = settings.getInt(KEY_PUSH_USED, 0)
        val reconciled = SalawatDailyCap.reconcilePushedToday(
            localPushed = used,
            serverDayTotal = serverDayTotal,
            previousYesterdayBaseline = previousYesterdayBaseline,
            currentYesterdayBaseline = currentYesterdayBaseline,
        )
        if (reconciled != used) settings.putInt(KEY_PUSH_USED, reconciled)
        return reconciled
    }

    /**
     * Persist the `yesterdayTotalScore` baseline last read from Firebase together with the epoch
     * millis it was read at. The baseline is what today's server-side count is measured against, so
     * keeping it (and its timing) on disk means a user who leaves and comes back later the same day
     * still knows where the day started without waiting for a fresh snapshot.
     */
    fun saveDailyBaseline(today: LocalDate, yesterdayTotalScore: Int, atMs: Long) {
        ensurePushToday(today)
        settings.putInt(KEY_PUSH_BASELINE, yesterdayTotalScore.coerceAtLeast(0))
        settings.putLong(KEY_PUSH_BASELINE_AT, atMs)
    }

    /** The stored baseline, or null when none has been fetched on [today] (a new Cairo day cleared it). */
    fun dailyBaseline(today: LocalDate): Int? {
        if (settings.getStringOrNull(KEY_PUSH_DATE) != today.toString()) return null
        if (settings.getLong(KEY_PUSH_BASELINE_AT, 0L) <= 0L) return null
        return settings.getInt(KEY_PUSH_BASELINE, 0)
    }

    /** Epoch millis the baseline above was fetched at, or 0 when it is absent/stale. */
    fun dailyBaselineFetchedAt(today: LocalDate): Long {
        if (settings.getStringOrNull(KEY_PUSH_DATE) != today.toString()) return 0L
        return settings.getLong(KEY_PUSH_BASELINE_AT, 0L)
    }

    /**
     * Last server-derived day total observed from a self-player snapshot on [today]. Used when
     * aligning today's local count after a cap discard if the in-memory player is momentarily unset.
     */
    fun saveLastServerDayTotal(today: LocalDate, serverDayTotal: Int) {
        ensurePushToday(today)
        settings.putInt(KEY_PUSH_SERVER_DAY, serverDayTotal.coerceAtLeast(0))
    }

    fun lastServerDayTotal(today: LocalDate): Int? {
        if (settings.getStringOrNull(KEY_PUSH_DATE) != today.toString()) return null
        if (!settings.hasKey(KEY_PUSH_SERVER_DAY)) return null
        return settings.getInt(KEY_PUSH_SERVER_DAY, 0)
    }

    /** Rolls the push ledger onto [today], clearing the previous day's usage and stale baseline. */
    private fun ensurePushToday(today: LocalDate) {
        val date = today.toString()
        if (settings.getStringOrNull(KEY_PUSH_DATE) == date) return
        settings.putString(KEY_PUSH_DATE, date)
        settings.putInt(KEY_PUSH_USED, 0)
        settings.remove(KEY_PUSH_BASELINE)
        settings.remove(KEY_PUSH_BASELINE_AT)
        settings.remove(KEY_PUSH_SERVER_DAY)
    }

    fun getNickname(): String? = settings.getStringOrNull(KEY_NICKNAME)?.takeIf { it.isNotBlank() }

    /** Leaderboard nickname when enabled; null when only the uid suffix would be shown. */
    fun shareableDisplayName(): String? =
        getNickname()?.trim()?.takeIf { it.isNotEmpty() && isNicknameEnabled }

    fun getPublishedName(): String =
        getNickname()?.takeIf { isNicknameEnabled } ?: getOrCreateUid().takeLast(6)
    fun setNickname(name: String?) {
        if (name.isNullOrBlank()) settings.remove(KEY_NICKNAME)
        else settings.putString(KEY_NICKNAME, name.trim().take(MAX_NICKNAME_LENGTH))
    }

    var isNicknameEnabled: Boolean
        get() = settings.getBoolean(KEY_NICKNAME_ENABLED, false)
        set(v) = settings.putBoolean(KEY_NICKNAME_ENABLED, v)

    var isNicknameAnnouncementShown: Boolean
        get() = settings.getBoolean(KEY_NICKNAME_ANNOUNCEMENT_SHOWN, false)
        set(v) = settings.putBoolean(KEY_NICKNAME_ANNOUNCEMENT_SHOWN, v)

    fun getSavedFcmToken(): String? = settings.getStringOrNull(KEY_FCM_TOKEN)
    fun saveLocalFcmToken(token: String) = settings.putString(KEY_FCM_TOKEN, token)

    /**
     * Latched anti-cheat quarantine state. The authoritative flag is the server's
     * `mohamed_lovers/strictMode/{uid}`; it is mirrored here so a cold start while offline still
     * keeps the restriction on. Only the server can clear it (by removing the flag), never a
     * local write. Tampering it can only weaken the device-side restriction — the server-side
     * ceilings in the RTDB rules still bound the score.
     */
    var isStrictModeLatched: Boolean
        get() = settings.getBoolean(KEY_STRICT_MODE_ACTIVE, false)
        set(value) = settings.putBoolean(KEY_STRICT_MODE_ACTIVE, value)

    /** Whether the quarantine warning was already shown on [dayKey] (once per Cairo day). */
    fun strictModeAlarmShownOn(dayKey: String): Boolean =
        settings.getStringOrNull(KEY_STRICT_ALARM_DATE) == dayKey

    fun markStrictModeAlarmShown(dayKey: String) =
        settings.putString(KEY_STRICT_ALARM_DATE, dayKey)

    fun isFcmTokenSynced(): Boolean = settings.getBoolean(KEY_FCM_TOKEN_SYNCED, false)
    fun setFcmTokenSynced(synced: Boolean) = settings.putBoolean(KEY_FCM_TOKEN_SYNCED, synced)

    @OptIn(kotlin.uuid.ExperimentalUuidApi::class)
    fun getOrCreateUid(): String {
        val raw = settings.getStringOrNull(KEY_UID)?.takeIf { it.isNotBlank() }
            ?: kotlin.uuid.Uuid.random().toString().also { settings.putString(KEY_UID, it) }
        return sha256hex(raw)
    }

    /**
     * Adopt a restored account: persist its raw uid (the backup code) as this device's identity
     * and drop the FCM token, so the next app start registers a fresh token under the restored
     * uid instead of leaving the previous account's token pointing at this device.
     */
    fun adoptRestoredUid(rawUid: String) {
        settings.putString(KEY_UID, rawUid)
        settings.remove(KEY_FCM_TOKEN)
        settings.putBoolean(KEY_FCM_TOKEN_SYNCED, false)
    }

    /** Overwrite the install date with the restored account's, so its age is preserved. */
    fun setInstallDate(date: String) {
        if (date.isNotBlank()) settings.putString(KEY_INSTALL_DATE, date)
    }

    @OptIn(kotlin.uuid.ExperimentalUuidApi::class)
    fun getRawUid(): String {
        return settings.getStringOrNull(KEY_UID)?.takeIf { it.isNotBlank() }
            ?: kotlin.uuid.Uuid.random().toString().also { settings.putString(KEY_UID, it) }
    }

    private companion object {
        private val PENDING_STATE_COUNT = Regex("""^\{"count":(\d+)""")
        const val KEY_UID = "user_uid"
        const val KEY_ALIAS = "alias"
        const val KEY_PENDING_ROUND_LEGACY = "pending_round_key"
        const val KEY_PENDING_COUNT_LEGACY = "pending_click_count"
        const val KEY_PENDING_ROUNDS_INDEX = "pending_rounds_index"
        const val ALIAS_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        const val KEY_INSTALL_DATE = "install_date"
        const val KEY_PERSONAL_BEST_RANK = "personal_best_rank"
        const val KEY_LAST_ROUND_TAPS = "last_round_taps"
        const val KEY_ROUND_RESULTS_SEEN = "round_results_seen_round"
        const val KEY_FCM_TOKEN = "fcm_token"
        const val KEY_FCM_TOKEN_SYNCED = "fcm_token_synced"
        const val KEY_LAST_QR_TS = "last_applied_qr_ts"
        const val KEY_LAST_MILESTONE_DATE = "last_milestone_date"
        const val KEY_LAST_MILESTONE_LEVEL = "last_milestone_level"
        const val KEY_LAST_PUBLISHED_BADGE_DATE = "last_published_badge_date"
        const val KEY_LAST_PUBLISHED_BADGE_LEVEL = "last_published_badge_level"
        const val KEY_LAST_KNOWN_RANK = "last_known_rank"
        const val KEY_LAST_SALAWAT_TS = "last_salawat_ts"
        // Per-Cairo-day ledger for manual ("record external") entry into the competition.
        const val KEY_MANUAL_DATE = "ml_manual_date"
        const val KEY_MANUAL_USED = "ml_manual_used"
        // Per-Cairo-day ledger for the hard competition push cap, plus the yesterdayTotalScore
        // baseline (and when it was fetched) the server-side day total is measured against.
        const val KEY_PUSH_DATE = "ml_push_date"
        const val KEY_PUSH_USED = "ml_push_used"
        const val KEY_PUSH_BASELINE = "ml_push_baseline"
        const val KEY_PUSH_BASELINE_AT = "ml_push_baseline_at"
        const val KEY_PUSH_SERVER_DAY = "ml_push_server_day"
        const val KEY_NICKNAME = "user_nickname"
        const val KEY_NICKNAME_ENABLED = "nickname_enabled"
        const val KEY_NICKNAME_ANNOUNCEMENT_SHOWN = "nickname_announcement_shown"
        // Server-owned anti-cheat quarantine latch + once-per-day warning dedup.
        const val KEY_STRICT_MODE_ACTIVE = "strict_mode_active"
        const val KEY_STRICT_ALARM_DATE = "strict_mode_alarm_date"
        const val MAX_NICKNAME_LENGTH = 20
    }
}

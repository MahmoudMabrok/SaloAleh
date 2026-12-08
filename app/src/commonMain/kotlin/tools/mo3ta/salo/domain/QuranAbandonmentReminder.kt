package tools.mo3ta.salo.domain

/** Two calendar days without qualifying Quran activity. */
const val QURAN_ABANDONMENT_IDLE_MS: Long = 48L * 60 * 60 * 1000

/** Minimum gap between abandonment reminders. */
const val QURAN_ABANDONMENT_NOTIFY_COOLDOWN_MS: Long = QURAN_ABANDONMENT_IDLE_MS

/** Inclusive start of night quiet hours (local wall clock). */
const val QURAN_ABANDONMENT_QUIET_START_HOUR: Int = 22

/** Exclusive end of night quiet hours — delivery allowed from this hour onward. */
const val QURAN_ABANDONMENT_QUIET_END_HOUR: Int = 7

const val QURAN_ABANDONMENT_DEFAULT_HOUR: Int = 20
const val QURAN_ABANDONMENT_DEFAULT_MINUTE: Int = 0

data class QuranAbandonmentReminderInput(
    val reminderEnabled: Boolean,
    /** `0` means the user has never logged qualifying Quran activity. */
    val lastQuranReadAtMs: Long,
    val lastNotifiedAtMs: Long,
    val nowMs: Long,
    val localHour: Int,
    val localMinute: Int,
    /** Device-local delivery threshold (converted from the Cairo wird time by the caller); ignored when [wirdReminderEnabled] is false. */
    val wirdReminderEnabled: Boolean,
    val wirdReminderHour: Int,
    val wirdReminderMinute: Int,
    /** Device-local calendar day (`yyyy-MM-dd`) when the khatma wird notification last posted, or null. */
    val khatmaWirdNotifiedLocalDate: String?,
    val todayLocalDate: String,
)

fun deliveryHourMinute(input: QuranAbandonmentReminderInput): Pair<Int, Int> {
    if (input.wirdReminderEnabled) {
        return input.wirdReminderHour to input.wirdReminderMinute
    }
    return QURAN_ABANDONMENT_DEFAULT_HOUR to QURAN_ABANDONMENT_DEFAULT_MINUTE
}

fun isQuranAbandonmentQuietHour(hour: Int): Boolean =
    hour >= QURAN_ABANDONMENT_QUIET_START_HOUR || hour < QURAN_ABANDONMENT_QUIET_END_HOUR

fun isQuranAbandonmentDeliveryMoment(localHour: Int, localMinute: Int, deliveryHour: Int, deliveryMinute: Int): Boolean {
    if (isQuranAbandonmentQuietHour(localHour)) return false
    val nowMinutes = localHour * 60 + localMinute
    val targetMinutes = deliveryHour * 60 + deliveryMinute
    return nowMinutes >= targetMinutes
}

fun shouldSendQuranAbandonmentReminder(input: QuranAbandonmentReminderInput): Boolean {
    if (!input.reminderEnabled) return false
    if (input.lastQuranReadAtMs <= 0L) return false
    val idleMs = input.nowMs - input.lastQuranReadAtMs
    if (idleMs < QURAN_ABANDONMENT_IDLE_MS) return false
    if (input.lastNotifiedAtMs > 0L) {
        val sinceLast = input.nowMs - input.lastNotifiedAtMs
        if (sinceLast < QURAN_ABANDONMENT_NOTIFY_COOLDOWN_MS) return false
    }
    if (input.khatmaWirdNotifiedLocalDate == input.todayLocalDate) return false
    val (deliveryHour, deliveryMinute) = deliveryHourMinute(input)
    return isQuranAbandonmentDeliveryMoment(input.localHour, input.localMinute, deliveryHour, deliveryMinute)
}

/** Full BigText body: verse block then the gentle nudge (no salutation attribution). */
fun formatQuranAbandonmentNotificationBody(verseBlock: String, nudgeLine: String): String =
    "$verseBlock\n$nudgeLine"
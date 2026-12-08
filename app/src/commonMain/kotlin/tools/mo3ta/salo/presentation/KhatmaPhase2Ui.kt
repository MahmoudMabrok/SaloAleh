package tools.mo3ta.salo.presentation

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.KhatmaFinishForecast
import tools.mo3ta.salo.domain.averageNewPagesPerDay
import tools.mo3ta.salo.domain.dailyWirdTarget
import tools.mo3ta.salo.domain.isWirdDone
import tools.mo3ta.salo.domain.khatmaFinishForecast
import tools.mo3ta.salo.domain.wirdProgressFraction

data class KhatmaPhase2Ui(
    val goalDate: LocalDate? = null,
    val dailyWirdTarget: Int = 0,
    val newUniquePagesToday: Int = 0,
    val wirdProgress: Float = 0f,
    val wirdDone: Boolean = false,
    val forecast: KhatmaFinishForecast? = null,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val abandonmentReminderEnabled: Boolean = true,
)

fun KhatmaStore.phase2Ui(khatma: KhatmaUi, today: LocalDate): KhatmaPhase2Ui {
    val number = khatma.number
    val goal = goalDate(number)
    val newToday = newUniquePagesOn(number, today)
    val wirdTarget = if (goal != null && !khatma.isComplete) {
        dailyWirdTarget(
            uniquePagesRead = khatma.readCount,
            newUniquePagesToday = newToday,
            today = today,
            goalDate = goal,
        )
    } else {
        0
    }
    val start = khatma.start
    val avg = if (start != null && !khatma.isComplete) {
        averageNewPagesPerDay(dailyLog(number), today, start)
    } else {
        null
    }
    val forecast = avg?.let {
        khatmaFinishForecast(
            remainingPages = khatma.remaining,
            today = today,
            averagePagesPerDay = it,
            goalDate = goal,
        )
    }
    val (hour, minute) = wirdReminderTime()
    return KhatmaPhase2Ui(
        goalDate = goal,
        dailyWirdTarget = wirdTarget,
        newUniquePagesToday = newToday,
        wirdProgress = wirdProgressFraction(newToday, wirdTarget),
        wirdDone = isWirdDone(newToday, wirdTarget),
        forecast = forecast,
        reminderEnabled = wirdReminderEnabled(),
        reminderHour = hour,
        reminderMinute = minute,
    )
}
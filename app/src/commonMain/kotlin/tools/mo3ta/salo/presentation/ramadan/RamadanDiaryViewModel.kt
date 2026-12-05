package tools.mo3ta.salo.presentation.ramadan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.data.baqiyat.BaqiyatStore
import tools.mo3ta.salo.data.dhikr.DhikrChallengeStore
import tools.mo3ta.salo.data.istighfar.IstighfarChallengeStore
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.ramadan.RamadanDiaryRepository
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore
import tools.mo3ta.salo.data.ramadan.RamadanReminderType
import tools.mo3ta.salo.domain.BAQIYAT_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.DHIKR_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.ISTIGHFAR_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.dailyWirdTarget
import tools.mo3ta.salo.domain.isWirdDone
import tools.mo3ta.salo.domain.ramadan.RAMADAN_PRAYER_CITIES
import tools.mo3ta.salo.domain.ramadan.RamadanCoreDeed
import tools.mo3ta.salo.domain.ramadan.RamadanDebugOverride
import tools.mo3ta.salo.domain.ramadan.RamadanExtraDeed
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase
import tools.mo3ta.salo.domain.ramadan.RamadanWindow
import tools.mo3ta.salo.domain.ramadan.RAMADAN_STREAK_MIN_SCORE
import tools.mo3ta.salo.domain.ramadan.computeRamadanPrayerTimes
import tools.mo3ta.salo.domain.ramadan.isRamadanLastTenDay
import tools.mo3ta.salo.domain.ramadan.isRamadanZakatFitrWindow
import tools.mo3ta.salo.domain.ramadan.plannedRamadanReminderTime
import tools.mo3ta.salo.domain.ramadan.plannedRamadanReminderUsesPrayerTimes
import tools.mo3ta.salo.domain.ramadan.ramadanCityById
import tools.mo3ta.salo.domain.ramadan.ramadanCountdownTeaserDaysUntil
import tools.mo3ta.salo.domain.ramadan.ramadanDayIndex
import tools.mo3ta.salo.domain.ramadan.ramadanScoreFromMask
import tools.mo3ta.salo.domain.ramadan.ramadanSectionPhase
import tools.mo3ta.salo.notification.RamadanReminderScheduler
import tools.mo3ta.salo.platform.HijriCalendarPlatform
import tools.mo3ta.salo.ui.ramadan.formatRamadanHeroGregorianHijri

class RamadanDiaryViewModel(
    private val store: RamadanDiaryStore,
    private val repository: RamadanDiaryRepository,
    private val khatmaStore: KhatmaStore,
    private val dhikrStore: DhikrChallengeStore,
    private val baqiyatStore: BaqiyatStore,
    private val istighfarStore: IstighfarChallengeStore,
) : ViewModel() {

    private val cairoTz = TimeZone.of("Africa/Cairo")

    private val _today = MutableStateFlow(buildTodayUi())
    val today: StateFlow<RamadanTodayUi> = _today.asStateFlow()

    private val _calendar = MutableStateFlow(buildCalendarUi())
    val calendar: StateFlow<RamadanCalendarUi?> = _calendar.asStateFlow()

    private val _reminders = MutableStateFlow(buildRemindersUi())
    val reminders: StateFlow<RamadanRemindersUi> = _reminders.asStateFlow()

    private val _eid = MutableStateFlow(buildEidUi())
    val eid: StateFlow<RamadanEidUi?> = _eid.asStateFlow()

    private val _settings = MutableStateFlow(buildSettingsUi())
    val settings: StateFlow<RamadanSettingsUi> = _settings.asStateFlow()

    private val _history = MutableStateFlow(RamadanHistoryUi(store.yearSummaries()))
    val history: StateFlow<RamadanHistoryUi> = _history.asStateFlow()

    private var communityCountCache: Int? = null

    fun refresh() {
        viewModelScope.launch {
            repository.refreshRemoteConfig()
            val dayKey = _today.value.dayKey
            repository.refreshCommunityCount(dayKey)?.let { snap ->
                if (snap.enabled) communityCountCache = snap.count
            }
            rebuildAll()
        }
    }

    private fun rebuildAll() {
        _today.value = buildTodayUi()
        _calendar.value = buildCalendarUi()
        _reminders.value = buildRemindersUi()
        _eid.value = buildEidUi()
        _settings.value = buildSettingsUi()
        _history.value = RamadanHistoryUi(store.yearSummaries())
        maybeArchiveCompletedYear()
    }

    fun toggleCore(deed: RamadanCoreDeed) {
        val ui = _today.value
        val mask = store.toggleCore(ui.dayKey, deed)
        if (deed == RamadanCoreDeed.Charity) {
            if (mask and deed.bit != 0) store.bumpCharityDay(ui.dayKey) else store.clearCharityDay(ui.dayKey)
        }
        finalizeDay(mask)
    }

    fun toggleExtra(deed: RamadanExtraDeed) {
        store.toggleExtra(_today.value.dayKey, deed)
        _today.update { it.copy(extraMask = store.extraMask(it.dayKey)) }
    }

    fun setStartOffset(days: Int) {
        store.setStartOffsetDays(days)
        store.setExplicitStart(null)
        rebuildAll()
        RamadanReminderScheduler.reapplyAll()
    }

    fun setExplicitStart(date: LocalDate?) {
        store.setExplicitStart(date)
        rebuildAll()
        RamadanReminderScheduler.reapplyAll()
    }

    fun setPrayerCity(cityId: String) {
        store.setPrayerCityId(cityId)
        rebuildAll()
        RamadanReminderScheduler.reapplyAll()
    }

    fun setSuhoorLeadMinutes(minutes: Int) {
        store.setSuhoorLeadMinutes(minutes)
        rebuildAll()
        RamadanReminderScheduler.reapplyAll()
    }

    fun setCommunityOptIn(enabled: Boolean) {
        store.setCommunityCounterOptIn(enabled)
        _settings.update { it.copy(communityOptIn = enabled) }
        _today.update { it.copy(communityOptIn = enabled) }
    }

    fun setDebugOverride(ordinal: Int) {
        val entry = RamadanDebugOverride.entries.getOrElse(ordinal) { RamadanDebugOverride.None }
        store.setDebugOverride(entry)
        rebuildAll()
    }

    fun dismissStartDayPrompt() {
        store.markStartDayPromptShown()
        _today.update { it.copy(showStartDayPrompt = false) }
    }

    fun applyRamadanKhatmaPreset() {
        val today = cairoToday()
        val phase = _today.value.sectionPhase
        val end = if (phase is RamadanSectionPhase.Ramadan) {
            val w = _today.value.window ?: return
            w.adjustedEnd
        } else {
            today.plus(DatePeriod(days = 29))
        }
        val khatma = khatmaStore.current(today)
        khatmaStore.setGoal(khatma.number, end)
        rebuildAll()
    }

    fun setReminder(type: RamadanReminderType, enabled: Boolean, hour: Int, minute: Int) {
        store.setReminder(type, enabled, hour, minute)
        _reminders.value = buildRemindersUi()
        RamadanReminderScheduler.reapplyAll()
    }

    fun setRemindersMaster(enabled: Boolean) {
        store.setRemindersEnabled(enabled)
        _reminders.value = buildRemindersUi()
        RamadanReminderScheduler.reapplyAll()
    }

    fun teaserDaysUntil(): Int? {
        val today = cairoToday()
        val window = repository.effectiveWindow(today) ?: return null
        if (ramadanSectionPhase(today, window, store.debugOverride()) !is RamadanSectionPhase.Hidden) return null
        return ramadanCountdownTeaserDaysUntil(window.adjustedStart, today)
    }

    private fun finalizeDay(mask: Int) {
        val ui = _today.value
        val score = ramadanScoreFromMask(mask)
        val yesterday = ui.today.minus(DatePeriod(days = 1))
        store.recordDayCompletion(ui.dayKey, yesterday.toString(), score)
        _today.value = ui.copy(coreMask = mask, score = score, streak = store.streakState().current)
        _calendar.value = buildCalendarUi()
        viewModelScope.launch {
            syncKhatmaCompletion()
            repository.maybeIncrementCommunity(ui.dayKey, score)
            repository.refreshCommunityCount(ui.dayKey)?.let { snap ->
                if (snap.enabled) {
                    communityCountCache = snap.count
                    _today.update { it.copy(communityCount = snap.count, communityEnabled = true) }
                }
            }
        }
    }

    private fun maybeArchiveCompletedYear() {
        val today = cairoToday()
        val window = repository.effectiveWindow(today) ?: return
        val phase = ramadanSectionPhase(today, window, store.debugOverride())
        if (phase !is RamadanSectionPhase.Eid) return
        val pages = store.aggregatePagesRead().coerceAtLeast(khatmaStore.current(today).pages.size)
        repository.archiveYearIfNeeded(window.hijriYear, today, pages)
        _history.value = RamadanHistoryUi(store.yearSummaries())
    }

    private fun syncQuranFromKhatma(dayKey: String, today: LocalDate, window: RamadanWindow?) {
        val snap = khatmaSnapshot(today, window)
        if (snap.wirdDone) {
            store.setCore(dayKey, RamadanCoreDeed.QuranWird, true)
        }
    }

    private fun syncKhatmaCompletion() {
        val today = cairoToday()
        val khatma = khatmaStore.current(today)
        if (khatma.pages.size >= KHATMA_PAGE_COUNT) {
            store.setKhatmaCompletedRamadan(true)
        }
    }

    private fun cairoToday(): LocalDate = Clock.System.todayIn(cairoTz)

    private fun diaryDateForPhase(
        today: LocalDate,
        window: RamadanWindow?,
        phase: RamadanSectionPhase,
    ): LocalDate {
        val w = window ?: return today
        return when (phase) {
            is RamadanSectionPhase.Ramadan ->
                w.adjustedStart.plus(DatePeriod(days = phase.dayOfMonth - 1))
            is RamadanSectionPhase.Eid ->
                w.eidStart.plus(DatePeriod(days = phase.dayOfShawwal - 1))
            is RamadanSectionPhase.Hidden -> today
        }
    }

    private fun prayerTimesFor(date: LocalDate) =
        runCatching {
            computeRamadanPrayerTimes(ramadanCityById(store.prayerCityId()), date)
        }.getOrNull()

    private fun buildTodayUi(): RamadanTodayUi {
        val today = cairoToday()
        val window = repository.effectiveWindow(today)
        val phase = ramadanSectionPhase(today, window, store.debugOverride())
        val diaryDate = diaryDateForPhase(today, window, phase)
        val dayKey = diaryDate.toString()
        syncQuranFromKhatma(dayKey, diaryDate, window)
        val mask = store.dayMask(dayKey)
        val score = ramadanScoreFromMask(mask)
        val showPrompt = phase is RamadanSectionPhase.Ramadan &&
            phase.dayOfMonth == 1 &&
            !store.startDayPromptShown()
        val hijri = HijriCalendarPlatform.gregorianToHijri(diaryDate)
        val city = ramadanCityById(store.prayerCityId())
        val remote = store.cachedRemoteConfig()
        val ramadanPhase = phase as? RamadanSectionPhase.Ramadan
        val lastTen = ramadanPhase?.let { isRamadanLastTenDay(it.dayOfMonth, it.length) } == true
        val zakatWindow = ramadanPhase?.let { isRamadanZakatFitrWindow(it.dayOfMonth, it.length) } == true
        return RamadanTodayUi(
            sectionPhase = phase,
            window = window,
            heroDateLine = formatRamadanHeroGregorianHijri(diaryDate, hijri),
            today = diaryDate,
            dayKey = dayKey,
            coreMask = mask,
            extraMask = store.extraMask(dayKey),
            score = score,
            streak = store.streakState().current,
            showStartDayPrompt = showPrompt,
            khatma = khatmaSnapshot(diaryDate, window),
            lastTenActive = lastTen,
            showZakatFitrDeed = zakatWindow,
            prayerTimes = prayerTimesFor(diaryDate),
            prayerCityName = city.nameAr,
            communityEnabled = remote.communityCounterEnabled,
            communityOptIn = store.communityCounterOptIn(),
            communityCount = communityCountCache,
            adhkarProgress = buildAdhkarProgress(diaryDate),
        )
    }

    private fun buildAdhkarProgress(date: LocalDate): RamadanAdhkarProgress = RamadanAdhkarProgress(
        dhikrToday = dhikrStore.todayCount(date),
        dhikrGoal = DHIKR_CHALLENGE_DAILY_GOAL,
        baqiyatCycles = baqiyatStore.todayCount(date),
        baqiyatGoal = BAQIYAT_CHALLENGE_DAILY_GOAL,
        istighfarToday = istighfarStore.todayCount(date),
        istighfarGoal = ISTIGHFAR_CHALLENGE_DAILY_GOAL,
    )

    private fun khatmaSnapshot(today: LocalDate, window: RamadanWindow?): RamadanKhatmaSnapshot {
        val khatma = khatmaStore.current(today)
        val goal = khatmaStore.goalDate(khatma.number)
        val newToday = khatmaStore.todayNewCount(today)
        val ramadanLen = window?.length ?: 30
        val target = if (goal != null) {
            dailyWirdTarget(
                uniquePagesRead = khatma.pages.size,
                newUniquePagesToday = newToday,
                today = today,
                goalDate = goal,
            )
        } else {
            kotlin.math.ceil(KHATMA_PAGE_COUNT.toDouble() / ramadanLen).toInt()
        }
        val ramadanTarget = kotlin.math.ceil(KHATMA_PAGE_COUNT.toDouble() / ramadanLen).toInt()
        val dayOfRamadan = window?.let { ramadanDayIndex(it, today) } ?: 1
        val juz = ((dayOfRamadan - 1) * 30 / ramadanLen).coerceIn(0, 29) + 1
        val pageHint = khatma.lastPage?.toString().orEmpty()
        return RamadanKhatmaSnapshot(
            hasGoal = goal != null,
            dailyTarget = target.coerceAtLeast(1),
            todayProgress = newToday,
            wirdDone = isWirdDone(newToday, target.coerceAtLeast(1)),
            percentOfRamadan = khatma.pages.size * 100 / KHATMA_PAGE_COUNT,
            pagesReadTotal = khatma.pages.size,
            ramadanPagesTarget = ramadanTarget,
            juzLabel = "$juz",
            surahLabel = pageHint,
        )
    }

    private fun buildCalendarUi(): RamadanCalendarUi? {
        val today = cairoToday()
        val window = repository.effectiveWindow(today) ?: return null
        val phase = ramadanSectionPhase(today, window, store.debugOverride())
        val diaryDate = diaryDateForPhase(today, window, phase)
        val scores = (1..window.length).map { index ->
            val date = window.adjustedStart.plus(DatePeriod(days = index - 1))
            RamadanDayScores(index, store.historyScore(date.toString()))
        }
        val known = scores.mapNotNull { it.score }
        val avg = if (known.isEmpty()) 0.0 else known.average()
        val completedDays = scores.count { (it.score ?: 0) >= RAMADAN_STREAK_MIN_SCORE }
        val khatma = khatmaStore.current(diaryDate)
        val pages = khatma.pages.size
        return RamadanCalendarUi(
            window = window,
            hijriYear = window.hijriYear,
            completedDays = completedDays,
            todayIndex = ramadanDayIndex(window, diaryDate),
            scores = scores,
            streak = store.streakState().current,
            longestStreak = store.streakState().longest,
            averageScore = avg,
            khatmaPercent = pages * 100 / KHATMA_PAGE_COUNT,
            khatmaPages = pages,
            khatmaTargetPages = KHATMA_PAGE_COUNT,
        )
    }

    private fun buildRemindersUi(): RamadanRemindersUi {
        val today = cairoToday()
        val window = repository.effectiveWindow(today)
        val phase = ramadanSectionPhase(today, window, store.debugOverride())
        val diaryDate = diaryDateForPhase(today, window, phase)
        val prayerTimes = prayerTimesFor(diaryDate)
        val ramadanPhase = phase as? RamadanSectionPhase.Ramadan
        val rows = RamadanReminderType.entries.map { type ->
            val planned = plannedRamadanReminderTime(
                type = type,
                prayerTimes = prayerTimes,
                suhoorLeadMinutes = store.suhoorLeadMinutes(),
                manualHour = store.reminderHour(type),
                manualMinute = store.reminderMinute(type),
                dayOfRamadan = ramadanPhase?.dayOfMonth,
                monthLength = ramadanPhase?.length,
            )
            RamadanReminderRowUi(
                id = type.id,
                titleKey = "ramadan_rem_${type.id}_title",
                subtitleKey = "ramadan_rem_${type.id}_subtitle",
                enabled = store.reminderEnabled(type),
                hour = store.reminderHour(type),
                minute = store.reminderMinute(type),
                scheduledHour = planned?.hour,
                scheduledMinute = planned?.minute,
                prayerLinked = plannedRamadanReminderUsesPrayerTimes(type, prayerTimes),
            )
        }
        val city = ramadanCityById(store.prayerCityId())
        return RamadanRemindersUi(
            masterEnabled = store.remindersEnabled(),
            items = rows,
            prayerCityId = city.id,
            prayerCityName = city.nameAr,
            suhoorLeadMinutes = store.suhoorLeadMinutes(),
            prayerTimes = prayerTimes,
            usesPrayerTimes = prayerTimes != null,
        )
    }

    private fun buildEidUi(): RamadanEidUi? {
        val today = cairoToday()
        val window = repository.effectiveWindow(today) ?: return null
        val phase = ramadanSectionPhase(today, window, store.debugOverride())
        if (phase !is RamadanSectionPhase.Eid && store.debugOverride() != RamadanDebugOverride.ForceEid) {
            return null
        }
        return RamadanEidUi(
            hijriYear = window.hijriYear,
            completedDays = store.completedProgramDays(),
            khatmaDone = store.khatmaCompletedRamadan(),
            pagesRead = store.aggregatePagesRead().coerceAtLeast(khatmaStore.current(today).pages.size),
            longestStreak = store.streakState().longest,
            charityDays = store.charityDays(),
            salawatMonth = store.salawatMonthTotal(),
        )
    }

    private fun buildSettingsUi(): RamadanSettingsUi {
        val today = cairoToday()
        val window = repository.effectiveWindow(today)
        val remote = store.cachedRemoteConfig()
        return RamadanSettingsUi(
            offsetDays = store.startOffsetDays(),
            explicitStart = store.explicitStart(),
            officialStart = window?.officialStart,
            adjustedStart = window?.adjustedStart,
            debugOverrideOrdinal = store.debugOverride().ordinal,
            prayerCityId = store.prayerCityId(),
            suhoorLeadMinutes = store.suhoorLeadMinutes(),
            communityOptIn = store.communityCounterOptIn(),
            communityCounterEnabled = remote.communityCounterEnabled,
            remoteManualWindow = remote.manualWindow() != null,
        )
    }

    fun isSectionVisible(): Boolean {
        val phase = _today.value.sectionPhase
        return phase !is RamadanSectionPhase.Hidden
    }

    fun prayerCities() = RAMADAN_PRAYER_CITIES
}
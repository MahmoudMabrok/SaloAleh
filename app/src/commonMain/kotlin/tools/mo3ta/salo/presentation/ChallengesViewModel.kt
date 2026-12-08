package tools.mo3ta.salo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.database
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.notification.KhatmaReminderScheduler
import tools.mo3ta.salo.notification.QuranAbandonmentReminderScheduler
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.alfhasana.AlfHasanaChallengeStore
import tools.mo3ta.salo.data.baqiyat.BaqiyatStore
import tools.mo3ta.salo.data.dhikr.DhikrChallengeStore
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.data.engagement.ChallengesLayoutMode
import tools.mo3ta.salo.data.engagement.ChallengesLayoutStore
import tools.mo3ta.salo.data.engagement.WeeklyGoalProgress
import tools.mo3ta.salo.data.engagement.WeeklyGoalStore
import tools.mo3ta.salo.data.ghars.GharsChallengeStore
import tools.mo3ta.salo.data.hawqala.HawqalaChallengeStore
import tools.mo3ta.salo.data.istighfar.IstighfarChallengeStore
import tools.mo3ta.salo.data.kalimat.KalimatChallengeStore
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.QuranChallengeStore
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import tools.mo3ta.salo.data.zabad.ZabadChallengeStore
import tools.mo3ta.salo.domain.ALBAQARA_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.ALF_HASANA_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.BAQIYAT_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.DHIKR_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.GHARS_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.HAWQALA_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.HeroesBoard
import tools.mo3ta.salo.domain.ISTIGHFAR_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.KALIMAT_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.QURAN_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.RoundStreakSnapshot
import tools.mo3ta.salo.domain.ZABAD_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.parseHeroesBoard

data class ChallengesTotals(
    val dhikr: Int = 0,
    val baqiyat: Int = 0,
    val istighfar: Int = 0,
    val zabad: Int = 0,
    val ghars: Int = 0,
    val quran: Int = 0,
    val albaqara: Int = 0,
    val alfHasana: Int = 0,
    val kalimat: Int = 0,
    val hawqala: Int = 0,
)

/**
 * All-time community totals per challenge (cumulative across every day). Server-maintained by
 * `generate-stats.js` at each challenge root and client-read-only.
 */
data class ChallengesOverallTotals(
    val dhikr: Int = 0,
    val baqiyat: Int = 0,
    val istighfar: Int = 0,
    val zabad: Int = 0,
    val ghars: Int = 0,
    val quran: Int = 0,
    val albaqara: Int = 0,
    val alfHasana: Int = 0,
    val kalimat: Int = 0,
    val hawqala: Int = 0,
)

class ChallengesViewModel(
    private val challengeBadgeStore: ChallengeBadgeStore,
    private val weeklyGoalStore: WeeklyGoalStore,
    private val layoutStore: ChallengesLayoutStore,
    private val dhikrStore: DhikrChallengeStore,
    private val baqiyatStore: BaqiyatStore,
    private val istighfarStore: IstighfarChallengeStore,
    private val zabadStore: ZabadChallengeStore,
    private val gharsStore: GharsChallengeStore,
    private val quranStore: QuranChallengeStore,
    private val khatmaStore: KhatmaStore,
    private val quranReadActivityStore: QuranReadActivityStore,
    private val alBaqaraStore: AlBaqaraChallengeStore,
    private val alfHasanaStore: AlfHasanaChallengeStore,
    private val kalimatStore: KalimatChallengeStore,
    private val hawqalaStore: HawqalaChallengeStore,
) : ViewModel() {

    private val cairoZone = TimeZone.of("Africa/Cairo")

    private val _totals = MutableStateFlow(ChallengesTotals())
    val totals: StateFlow<ChallengesTotals> = _totals.asStateFlow()

    private val _overallTotals = MutableStateFlow(ChallengesOverallTotals())
    val overallTotals: StateFlow<ChallengesOverallTotals> = _overallTotals.asStateFlow()

    private val _heroesBoard = MutableStateFlow<HeroesBoard?>(null)
    val heroesBoard: StateFlow<HeroesBoard?> = _heroesBoard.asStateFlow()

    private val _heroesLoading = MutableStateFlow(false)
    val heroesLoading: StateFlow<Boolean> = _heroesLoading.asStateFlow()

    private val _showHeroesSheet = MutableStateFlow(false)
    val showHeroesSheet: StateFlow<Boolean> = _showHeroesSheet.asStateFlow()

    fun openHeroesSheet() {
        _showHeroesSheet.value = true
    }

    fun dismissHeroesSheet() {
        _showHeroesSheet.value = false
    }

    private val _streaks = MutableStateFlow(challengeBadgeStore.getCurrentStreaks(Clock.System.todayIn(cairoZone)))
    val streaks: StateFlow<Map<ChallengeType, Int>> = _streaks.asStateFlow()

    private val _participatedToday = MutableStateFlow(challengeBadgeStore.getActiveChallenges(Clock.System.todayIn(cairoZone)))
    val participatedToday: StateFlow<Set<ChallengeType>> = _participatedToday.asStateFlow()

    private val _weekly = MutableStateFlow(weeklyGoalStore.snapshotAll(Clock.System.todayIn(cairoZone)))
    val weekly: StateFlow<Map<ChallengeType, WeeklyGoalProgress>> = _weekly.asStateFlow()

    private val _layoutMode = MutableStateFlow(layoutStore.layoutMode)
    val layoutMode: StateFlow<ChallengesLayoutMode> = _layoutMode.asStateFlow()

    private val _showLayoutHint = MutableStateFlow(!layoutStore.layoutHintSeen)
    val showLayoutHint: StateFlow<Boolean> = _showLayoutHint.asStateFlow()

    private val _challengeSnapshots = MutableStateFlow<Map<ChallengeType, ChallengeDailySnapshot>>(emptyMap())
    val challengeSnapshots: StateFlow<Map<ChallengeType, ChallengeDailySnapshot>> = _challengeSnapshots.asStateFlow()

    private val _albaqaraSnapshot = MutableStateFlow(ChallengeDailySnapshot())
    val albaqaraSnapshot: StateFlow<ChallengeDailySnapshot> = _albaqaraSnapshot.asStateFlow()

    private val _quranHero = MutableStateFlow(ChallengesQuranHeroState())
    val quranHero: StateFlow<ChallengesQuranHeroState> = _quranHero.asStateFlow()

    private val _daySummary = MutableStateFlow(ChallengesDaySummary())
    val daySummary: StateFlow<ChallengesDaySummary> = _daySummary.asStateFlow()

    fun setLayoutMode(mode: ChallengesLayoutMode) {
        layoutStore.layoutMode = mode
        _layoutMode.value = mode
    }

    fun reloadLayoutPreference() {
        _layoutMode.value = layoutStore.layoutMode
        _showLayoutHint.value = !layoutStore.layoutHintSeen
    }

    fun dismissLayoutHint() {
        layoutStore.layoutHintSeen = true
        _showLayoutHint.value = false
    }

    fun saveKhatmaGoalSettings(
        goalDate: LocalDate?,
        reminderEnabled: Boolean,
        hour: Int,
        minute: Int,
        abandonmentReminderEnabled: Boolean,
    ) {
        val today = Clock.System.todayIn(cairoZone)
        val number = khatmaStore.current(today).number
        khatmaStore.setGoal(number, goalDate)
        khatmaStore.setWirdReminderEnabled(reminderEnabled)
        khatmaStore.setWirdReminderTime(hour, minute)
        quranReadActivityStore.setAbandonmentReminderEnabled(abandonmentReminderEnabled)
        KhatmaReminderScheduler.apply(reminderEnabled, hour, minute)
        QuranAbandonmentReminderScheduler.apply(abandonmentReminderEnabled)
        refreshLocalSnapshots(today)
    }

    fun saveKhatmaWirdEdit(
        goalDate: LocalDate,
        reminderEnabled: Boolean,
        hour: Int,
        minute: Int,
        abandonmentReminderEnabled: Boolean,
    ) {
        val today = Clock.System.todayIn(cairoZone)
        if (goalDate < today) return
        val number = khatmaStore.current(today).number
        khatmaStore.setGoal(number, goalDate)
        khatmaStore.setWirdReminderEnabled(reminderEnabled)
        khatmaStore.setWirdReminderTime(hour, minute)
        quranReadActivityStore.setAbandonmentReminderEnabled(abandonmentReminderEnabled)
        KhatmaReminderScheduler.apply(reminderEnabled, hour, minute)
        QuranAbandonmentReminderScheduler.apply(abandonmentReminderEnabled)
        refreshLocalSnapshots(today)
    }

    fun refreshWeeklyGoals() {
        _weekly.value = weeklyGoalStore.snapshotAll(Clock.System.todayIn(cairoZone))
    }

    fun onScreenEntered() {
        val today = Clock.System.todayIn(cairoZone)
        _streaks.value = challengeBadgeStore.getCurrentStreaks(today)
        _participatedToday.value = challengeBadgeStore.getActiveChallenges(today)
        _layoutMode.value = layoutStore.layoutMode
        refreshLocalSnapshots(today)
        hydrateWeekly(today)
        _heroesLoading.value = _heroesBoard.value == null
        viewModelScope.launch {
            val dateKey = today.toString()
            val db = runCatching { Firebase.database }.getOrNull() ?: run {
                _heroesLoading.value = false
                return@launch
            }

            val heroes = async { readHeroes(db) }

            val dhikr = async { readTotal(db, "100_challenge/$dateKey/totalTodayDhikr") }
            val baqiyat = async { readTotal(db, "baqiyat_saliha/$dateKey/totalTodayBaqiyat") }
            val istighfar = async { readTotal(db, "istighfar_challenge/$dateKey/totalTodayIstighfar") }
            val zabad = async { readTotal(db, "zabad_challenge/$dateKey/totalTodayZabad") }
            val ghars = async { readTotal(db, "ghars_challenge/$dateKey/totalTodayGhars") }
            val quran = async { readTotal(db, "quran_challenge/$dateKey/totalTodayQuran") }
            val albaqara = async { readTotal(db, "albaqara_challenge/$dateKey/totalTodayAlBaqara") }
            val alfHasana = async { readTotal(db, "alf_hasana_challenge/$dateKey/totalTodayAlfHasana") }
            val kalimat = async { readTotal(db, "kalimat_challenge/$dateKey/totalTodayKalimat") }
            val hawqala = async { readTotal(db, "hawqala_challenge/$dateKey/totalTodayHawqala") }

            val dhikrAll = async { readTotal(db, "100_challenge/totalDhkr") }
            val baqiyatAll = async { readTotal(db, "baqiyat_saliha/totalBaqiyat") }
            val istighfarAll = async { readTotal(db, "istighfar_challenge/totalIstighfar") }
            val zabadAll = async { readTotal(db, "zabad_challenge/totalZabad") }
            val gharsAll = async { readTotal(db, "ghars_challenge/totalGhars") }
            val quranAll = async { readTotal(db, "quran_challenge/totalQuran") }
            val albaqaraAll = async { readTotal(db, "albaqara_challenge/totalAlBaqara") }
            val alfHasanaAll = async { readTotal(db, "alf_hasana_challenge/totalAlfHasana") }
            val kalimatAll = async { readTotal(db, "kalimat_challenge/totalKalimat") }
            val hawqalaAll = async { readTotal(db, "hawqala_challenge/totalHawqala") }

            _totals.update {
                ChallengesTotals(
                    dhikr = dhikr.await(),
                    baqiyat = baqiyat.await(),
                    istighfar = istighfar.await(),
                    zabad = zabad.await(),
                    ghars = ghars.await(),
                    quran = quran.await(),
                    albaqara = albaqara.await(),
                    alfHasana = alfHasana.await(),
                    kalimat = kalimat.await(),
                    hawqala = hawqala.await(),
                )
            }

            _overallTotals.update {
                ChallengesOverallTotals(
                    dhikr = dhikrAll.await(),
                    baqiyat = baqiyatAll.await(),
                    istighfar = istighfarAll.await(),
                    zabad = zabadAll.await(),
                    ghars = gharsAll.await(),
                    quran = quranAll.await(),
                    albaqara = albaqaraAll.await(),
                    alfHasana = alfHasanaAll.await(),
                    kalimat = kalimatAll.await(),
                    hawqala = hawqalaAll.await(),
                )
            }

            refreshLocalSnapshots(Clock.System.todayIn(cairoZone))

            _heroesBoard.value = heroes.await()
            _heroesLoading.value = false
        }
    }

    /** Snapshot of a challenge's streak freeze state (for the freeze dialog). */
    fun streakSnapshot(challenge: ChallengeType): RoundStreakSnapshot {
        val today = Clock.System.todayIn(cairoZone)
        return challengeBadgeStore.snapshot(challenge, today)
    }

    /** Freeze a challenge streak for [days] and refresh the live streaks. */
    fun freezeChallengeStreak(challenge: ChallengeType, days: Int) {
        val today = Clock.System.todayIn(cairoZone)
        challengeBadgeStore.activateFreeze(challenge, days, today)
        _streaks.value = challengeBadgeStore.getCurrentStreaks(today)
    }

    private fun refreshLocalSnapshots(today: kotlinx.datetime.LocalDate) {
        val totals = _totals.value
        val overall = _overallTotals.value
        val streakMap = _streaks.value

        _challengeSnapshots.value = mapOf(
            ChallengeType.DHIKR to snapshot(
                dhikrStore.todayCount(today),
                DHIKR_CHALLENGE_DAILY_GOAL,
                totals.dhikr,
                overall.dhikr,
                streakMap[ChallengeType.DHIKR] ?: 0,
            ),
            ChallengeType.BAQIYAT to snapshot(
                baqiyatStore.todayCount(today),
                BAQIYAT_CHALLENGE_DAILY_GOAL,
                totals.baqiyat,
                overall.baqiyat,
                streakMap[ChallengeType.BAQIYAT] ?: 0,
            ),
            ChallengeType.ISTIGHFAR to snapshot(
                istighfarStore.todayCount(today),
                ISTIGHFAR_CHALLENGE_DAILY_GOAL,
                totals.istighfar,
                overall.istighfar,
                streakMap[ChallengeType.ISTIGHFAR] ?: 0,
            ),
            ChallengeType.ZABAD to snapshot(
                zabadStore.todayCount(today),
                ZABAD_CHALLENGE_DAILY_GOAL,
                totals.zabad,
                overall.zabad,
                streakMap[ChallengeType.ZABAD] ?: 0,
            ),
            ChallengeType.GHARS to snapshot(
                gharsStore.todayCount(today),
                GHARS_CHALLENGE_DAILY_GOAL,
                totals.ghars,
                overall.ghars,
                streakMap[ChallengeType.GHARS] ?: 0,
            ),
            ChallengeType.QURAN to snapshot(
                quranStore.todayCount(today),
                QURAN_CHALLENGE_DAILY_GOAL,
                totals.quran,
                overall.quran,
                streakMap[ChallengeType.QURAN] ?: 0,
            ),
            ChallengeType.ALF_HASANA to snapshot(
                alfHasanaStore.todayCount(today),
                ALF_HASANA_CHALLENGE_DAILY_GOAL,
                totals.alfHasana,
                overall.alfHasana,
                streakMap[ChallengeType.ALF_HASANA] ?: 0,
            ),
            ChallengeType.KALIMAT to snapshot(
                kalimatStore.todayCount(today),
                KALIMAT_CHALLENGE_DAILY_GOAL,
                totals.kalimat,
                overall.kalimat,
                streakMap[ChallengeType.KALIMAT] ?: 0,
            ),
            ChallengeType.HAWQALA to snapshot(
                hawqalaStore.todayCount(today),
                HAWQALA_CHALLENGE_DAILY_GOAL,
                totals.hawqala,
                overall.hawqala,
                streakMap[ChallengeType.HAWQALA] ?: 0,
            ),
        )

        _albaqaraSnapshot.value = snapshot(
            alBaqaraStore.todayCount(today),
            ALBAQARA_CHALLENGE_DAILY_GOAL,
            totals.albaqara,
            overall.albaqara,
            streak = 0,
        )

        val khatmaUi = khatmaStore.toKhatmaUi(today)
        val phase2 = khatmaUi.phase2.copy(
            abandonmentReminderEnabled = quranReadActivityStore.abandonmentReminderEnabled(),
        )
        _quranHero.value = ChallengesQuranHeroState(
            khatma = khatmaUi,
            phase2 = phase2,
            challengeTodayCount = quranStore.todayCount(today),
            hasFinishGoal = khatmaUi.phase2.goalDate != null,
        )

        _daySummary.value = buildDaySummary(
            challengeSnapshots = _challengeSnapshots.value,
            albaqara = _albaqaraSnapshot.value,
            streaks = streakMap,
        )
    }

    private fun hydrateWeekly(today: kotlinx.datetime.LocalDate) {
        weeklyGoalStore.syncFromTodayCount(ChallengeType.DHIKR, today, dhikrStore.todayCount(today))
        weeklyGoalStore.syncFromTodayCount(ChallengeType.BAQIYAT, today, baqiyatStore.todayCount(today))
        weeklyGoalStore.syncFromTodayCount(ChallengeType.ISTIGHFAR, today, istighfarStore.todayCount(today))
        weeklyGoalStore.syncFromTodayCount(ChallengeType.ZABAD, today, zabadStore.todayCount(today))
        weeklyGoalStore.syncFromTodayCount(ChallengeType.GHARS, today, gharsStore.todayCount(today))
        weeklyGoalStore.syncFromTodayCount(ChallengeType.QURAN, today, quranStore.todayCount(today))
        weeklyGoalStore.syncFromTodayCount(ChallengeType.ALF_HASANA, today, alfHasanaStore.todayCount(today))
        weeklyGoalStore.syncFromTodayCount(ChallengeType.KALIMAT, today, kalimatStore.todayCount(today))
        weeklyGoalStore.syncFromTodayCount(ChallengeType.HAWQALA, today, hawqalaStore.todayCount(today))
        _weekly.value = weeklyGoalStore.snapshotAll(today)
    }

    private suspend fun readHeroes(db: dev.gitlive.firebase.database.FirebaseDatabase): HeroesBoard? {
        return runCatching {
            val snapshot = db.reference("mohamed_lovers/heroes").valueEvents.first()
            if (!snapshot.exists) null else parseHeroesBoard(snapshot.value)?.takeIf { it.hasAny }
        }.getOrNull()
    }

    private suspend fun readTotal(db: dev.gitlive.firebase.database.FirebaseDatabase, path: String): Int {
        return runCatching {
            (db.reference(path).valueEvents.first().value as? Number)?.toInt() ?: 0
        }.getOrDefault(0)
    }

    private fun snapshot(
        todayCount: Int,
        dailyGoal: Int,
        communityToday: Int,
        lifetimeTotal: Int,
        streak: Int,
    ) = ChallengeDailySnapshot(
        todayCount = todayCount,
        dailyGoal = dailyGoal,
        communityToday = communityToday,
        lifetimeTotal = lifetimeTotal,
        streak = streak,
    )

    companion object {
        fun buildDaySummary(
            challengeSnapshots: Map<ChallengeType, ChallengeDailySnapshot>,
            albaqara: ChallengeDailySnapshot,
            streaks: Map<ChallengeType, Int>,
        ): ChallengesDaySummary {
            val tracked = CHALLENGES_DAILY_SUMMARY_TYPES.mapNotNull { challengeSnapshots[it] } + albaqara
            val completed = tracked.count { it.isComplete }
            val inProgress = tracked.count { !it.isComplete && it.todayCount > 0 }
            val notStarted = tracked.count { !it.isComplete && it.todayCount == 0 }
            val longestStreak = streaks.values.maxOrNull() ?: 0
            return ChallengesDaySummary(
                completed = completed,
                inProgress = inProgress,
                notStarted = notStarted,
                total = tracked.size,
                longestStreak = longestStreak,
            )
        }
    }
}
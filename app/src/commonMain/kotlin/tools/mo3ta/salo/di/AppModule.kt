package tools.mo3ta.salo.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module
import tools.mo3ta.salo.data.billing.PremiumStore
import tools.mo3ta.salo.data.referral.ReferralStore
import tools.mo3ta.salo.data.MilestoneTracker
import tools.mo3ta.salo.data.baqiyat.BaqiyatFirebaseClient
import tools.mo3ta.salo.data.baqiyat.BaqiyatStore
import tools.mo3ta.salo.data.dhikr.DhikrChallengeFirebaseClient
import tools.mo3ta.salo.data.dhikr.DhikrChallengeStore
import tools.mo3ta.salo.data.istighfar.IstighfarChallengeFirebaseClient
import tools.mo3ta.salo.data.istighfar.IstighfarChallengeStore
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeFirebaseClient
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.zabad.ZabadChallengeFirebaseClient
import tools.mo3ta.salo.data.zabad.ZabadChallengeStore
import tools.mo3ta.salo.data.ghars.GharsChallengeFirebaseClient
import tools.mo3ta.salo.data.ghars.GharsChallengeStore
import tools.mo3ta.salo.data.quran.HijriMonthDistinctMushafPagesStore
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.data.quran.MushafLettersTodayStore
import tools.mo3ta.salo.data.quran.MushafPageLettersIntroStore
import tools.mo3ta.salo.data.quran.MushafTapTurnOnboardingStore
import tools.mo3ta.salo.data.quran.QuranChallengeFirebaseClient
import tools.mo3ta.salo.data.quran.QuranChallengeStore
import tools.mo3ta.salo.data.quran.QuranMushafMilestoneStore
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import tools.mo3ta.salo.data.alfhasana.AlfHasanaChallengeFirebaseClient
import tools.mo3ta.salo.data.alfhasana.AlfHasanaChallengeStore
import tools.mo3ta.salo.data.kalimat.KalimatChallengeFirebaseClient
import tools.mo3ta.salo.data.kalimat.KalimatChallengeStore
import tools.mo3ta.salo.data.hawqala.HawqalaChallengeFirebaseClient
import tools.mo3ta.salo.data.hawqala.HawqalaChallengeStore
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.data.engagement.ChallengesHubCommunityCache
import tools.mo3ta.salo.data.engagement.ChallengesLayoutStore
import tools.mo3ta.salo.data.engagement.ChallengesOrderStore
import tools.mo3ta.salo.data.engagement.DailyGoalHapticFeedback
import tools.mo3ta.salo.data.engagement.DailyGoalStore
import tools.mo3ta.salo.data.engagement.EngagementStore
import tools.mo3ta.salo.data.engagement.OsmaBadgeCoordinator
import tools.mo3ta.salo.data.engagement.OsmaBadgeStore
import tools.mo3ta.salo.data.engagement.RoundStreakStore
import tools.mo3ta.salo.data.engagement.WeeklyGoalStore
import tools.mo3ta.salo.data.firebase.FirestoreMirror
import tools.mo3ta.salo.data.firebase.MohamedLoversFirebaseApi
import tools.mo3ta.salo.data.firebase.MohamedLoversFirebaseClient
import tools.mo3ta.salo.data.hadith.DailyHadithStore
import tools.mo3ta.salo.data.hadith.HadithListRepository
import tools.mo3ta.salo.data.heart.HeartStore
import tools.mo3ta.salo.data.home.RankStripPulseStore
import tools.mo3ta.salo.data.language.LanguageStore
import tools.mo3ta.salo.data.salawat.SalawatVariantStore
import tools.mo3ta.salo.data.notification.NotificationSettingsStore
import tools.mo3ta.salo.data.ahladhikr.AhlAdhikrRemote
import tools.mo3ta.salo.data.ahladhikr.AhlAdhikrRemoteDataSource
import tools.mo3ta.salo.data.ahladhikr.AhlAdhikrRepository
import tools.mo3ta.salo.data.ahladhikr.AhlAdhikrStore
import tools.mo3ta.salo.data.ahlalfadl.AhlAlfadlRemote
import tools.mo3ta.salo.data.ahlalfadl.AhlAlfadlRemoteDataSource
import tools.mo3ta.salo.data.ahlalfadl.AhlAlfadlRepository
import tools.mo3ta.salo.data.ahlalfadl.AhlAlfadlStore
import tools.mo3ta.salo.data.community.CommunityExperiences
import tools.mo3ta.salo.data.community.ExperiencesIntroStore
import tools.mo3ta.salo.data.onboarding.OnboardingStore
import tools.mo3ta.salo.data.opens.OpensCounterRemote
import tools.mo3ta.salo.data.opens.OpensCounterRemoteDataSource
import tools.mo3ta.salo.data.opens.OpensCounterRepository
import tools.mo3ta.salo.data.opens.OpensCounterStore
import tools.mo3ta.salo.data.community.ExperiencesApiOrigin
import tools.mo3ta.salo.data.community.ExperiencesRemote
import tools.mo3ta.salo.data.community.ExperiencesRemoteDataSource
import tools.mo3ta.salo.data.community.ExperiencesRepository
import tools.mo3ta.salo.data.groups.FriendGroups
import tools.mo3ta.salo.data.groups.FriendGroupsFirebaseClient
import tools.mo3ta.salo.data.groups.FriendGroupsSessionCache
import tools.mo3ta.salo.data.groups.GroupsRepository
import tools.mo3ta.salo.data.groups.SessionCachedFriendGroups
import tools.mo3ta.salo.data.community.FirebaseExperiencesApiOrigin
import tools.mo3ta.salo.data.community.GitLiveExperiencesRemoteConfigReader
import tools.mo3ta.salo.data.community.experiencesApiLocalConfig
import tools.mo3ta.salo.data.remote.HadithRemoteDataSource
import tools.mo3ta.salo.data.remote.createHttpClient
import tools.mo3ta.salo.data.league.GitLiveLeaguesRemoteConfigReader
import tools.mo3ta.salo.data.league.LeagueCache
import tools.mo3ta.salo.data.league.LeagueIntroStore
import tools.mo3ta.salo.data.league.LeagueLayoutStore
import tools.mo3ta.salo.data.league.LeagueRemote
import tools.mo3ta.salo.data.league.LeagueRemoteDataSource
import tools.mo3ta.salo.data.league.LeagueRepository
import tools.mo3ta.salo.data.league.LeaguesFeatureGate
import tools.mo3ta.salo.data.league.LeaguesRemoteConfigReader
import tools.mo3ta.salo.data.roundresults.RoundResultsRemote
import tools.mo3ta.salo.data.roundresults.RoundResultsRemoteDataSource
import tools.mo3ta.salo.data.reminder.AlKahfReminderStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.data.update.UpdateChecker
import tools.mo3ta.salo.data.security.AutoClickGuardStore
import tools.mo3ta.salo.data.update.UpdatePromptStore
import tools.mo3ta.salo.domain.AccountRestoreManager
import tools.mo3ta.salo.domain.ChallengeLifetimeLink
import tools.mo3ta.salo.data.session.LocalAccountReset
import tools.mo3ta.salo.domain.MohamedLoversRepository
import tools.mo3ta.salo.domain.RoundScoreMaskGate
import tools.mo3ta.salo.data.tendays.TenDaysStore
import tools.mo3ta.salo.data.tendays.TenDaysFirebaseClient
import tools.mo3ta.salo.audio.TakbeerSoundPlayer
import tools.mo3ta.salo.audio.createTakbeerSoundPlayer
import tools.mo3ta.salo.presentation.AccountBackupViewModel
import tools.mo3ta.salo.presentation.AchievementsViewModel
import tools.mo3ta.salo.presentation.BaqiyatViewModel
import tools.mo3ta.salo.presentation.ChallengesViewModel
import tools.mo3ta.salo.presentation.DhikrChallengeViewModel
import tools.mo3ta.salo.presentation.IstighfarChallengeViewModel
import tools.mo3ta.salo.presentation.AlBaqaraChallengeViewModel
import tools.mo3ta.salo.presentation.ZabadChallengeViewModel
import tools.mo3ta.salo.presentation.GharsChallengeViewModel
import tools.mo3ta.salo.presentation.QuranChallengeViewModel
import tools.mo3ta.salo.presentation.AlfHasanaChallengeViewModel
import tools.mo3ta.salo.presentation.KalimatChallengeViewModel
import tools.mo3ta.salo.presentation.HawqalaChallengeViewModel
import tools.mo3ta.salo.presentation.ExperiencesViewModel
import tools.mo3ta.salo.presentation.GroupDetailViewModel
import tools.mo3ta.salo.presentation.GroupsListViewModel
import tools.mo3ta.salo.presentation.GroupsRankingViewModel
import tools.mo3ta.salo.presentation.AhlAdhikrViewModel
import tools.mo3ta.salo.presentation.AhlAlfadlViewModel
import tools.mo3ta.salo.presentation.HadithListViewModel
import tools.mo3ta.salo.presentation.MohamedLoversViewModel
import tools.mo3ta.salo.presentation.TakbeerSessionViewModel
import tools.mo3ta.salo.presentation.TenDaysViewModel
import tools.mo3ta.salo.data.ramadan.RamadanCommunityRemote
import tools.mo3ta.salo.data.ramadan.RamadanCommunityRemoteDataSource
import tools.mo3ta.salo.data.ramadan.RamadanDiaryRepository
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore
import tools.mo3ta.salo.presentation.ramadan.RamadanDiaryViewModel
import tools.mo3ta.salo.presentation.RamadanPrepViewModel
import tools.mo3ta.salo.presentation.RajabPrepViewModel
import tools.mo3ta.salo.presentation.RajabAdhkarViewModel
import tools.mo3ta.salo.data.rajab.RajabAdhkarStore
import tools.mo3ta.salo.data.rajab.RajabCompletionsFirebaseClient
import tools.mo3ta.salo.data.rajab.RajabLatestRemote
import tools.mo3ta.salo.data.rajab.RajabLatestRemoteDataSource
import tools.mo3ta.salo.data.rajab.RajabLatestRepository
import tools.mo3ta.salo.data.rajab.RajabLatestStore
import tools.mo3ta.salo.data.rajab.RajabMonthlyStatsRemoteDataSource
import tools.mo3ta.salo.data.rajab.RajabSadaqaAmountStore
import tools.mo3ta.salo.data.rajab.RajabSadaqaPrivateMonthTotals
import tools.mo3ta.salo.data.rajab.RajabSadaqaRepository
import tools.mo3ta.salo.data.rajab.RajabWirdAttestationStore
import tools.mo3ta.salo.data.rajab.RajabWirdMonthlyStatsStore
import tools.mo3ta.salo.domain.rajab.RajabPrepPrivateMonthTotals
import tools.mo3ta.salo.data.rajab.RajabWirdCompletionsWriter
import tools.mo3ta.salo.data.rajab.RajabMonthCertificateDisplayStore
import tools.mo3ta.salo.data.rajab.RajabWorksIntroStore
import tools.mo3ta.salo.data.rajab.RajabKhatmaReportStore
import tools.mo3ta.salo.rajab.RajabNavigator
import tools.mo3ta.salo.rajab.RajabWorksCoachController
import tools.mo3ta.salo.ramadanprep.RamadanPrepNavigator
import tools.mo3ta.salo.ramadanprep.RamadanPrepRemoteDataSource
import tools.mo3ta.salo.ramadanprep.RamadanPrepRepository
import tools.mo3ta.salo.featuredapps.FeaturedAppsBundledLoader
import tools.mo3ta.salo.featuredapps.FeaturedAppsRemoteDataSource
import tools.mo3ta.salo.featuredapps.FeaturedAppsRepository
import tools.mo3ta.salo.featuredapps.FeaturedAppsStore
import tools.mo3ta.salo.presentation.FeaturedAppsViewModel
import tools.mo3ta.salo.ramadanprep.RamadanPrepStore

val appModule = module {
    single { FirestoreMirror() }
    single { MohamedLoversFirebaseClient(get(), get(), get()) } bind MohamedLoversFirebaseApi::class
    single { MohamedLoversSessionStore(get()) }
    single { UpdatePromptStore(get()) }
    single { AutoClickGuardStore(get()) }
    single { AlKahfReminderStore(get()) }
    single { ExperiencesIntroStore(get()) }
    single { OnboardingStore(get()) }
    single { UpdateChecker(get(), get()) }
    single { EngagementStore(get()) }
    single { DailyGoalStore(get()) }
    single { DailyGoalHapticFeedback(get<NotificationSettingsStore>(), get<DailyGoalStore>()) }
    single { RoundStreakStore(get()) }
    single { OsmaBadgeStore(get()) }
    single { OsmaBadgeCoordinator(get(), get(), get(), get(), get(), get()) }
    single { ChallengeBadgeStore(get()) }
    single { ChallengesLayoutStore(get()) }
    single { ChallengesOrderStore(get()) }
    single { ChallengesHubCommunityCache(get()) }
    single { WeeklyGoalStore(get()) }
    single { HeartStore(get()) }
    single { DhikrChallengeStore(get()) }
    single { DhikrChallengeFirebaseClient(get(), get()) }
    single { IstighfarChallengeStore(get()) }
    single { IstighfarChallengeFirebaseClient(get(), get()) }
    single { AlBaqaraChallengeStore(get()) }
    single { AlBaqaraChallengeFirebaseClient(get(), get()) }
    single { ZabadChallengeStore(get()) }
    single { ZabadChallengeFirebaseClient(get(), get()) }
    single { GharsChallengeStore(get()) }
    single { GharsChallengeFirebaseClient(get(), get()) }
    single { QuranChallengeStore(get()) }
    single { QuranMushafMilestoneStore(get()) }
    single { HijriMonthDistinctMushafPagesStore(get()) }
    single { KhatmaStore(get(), get()) }
    single { QuranReadActivityStore(get()) }
    single { MushafReaderPreferences(get()) }
    single { MushafTapTurnOnboardingStore(get()) }
    single { MushafPageLettersIntroStore(get()) }
    single { MushafLettersTodayStore(get()) }
    single { QuranChallengeFirebaseClient(get(), get()) }
    single { AlfHasanaChallengeStore(get()) }
    single { AlfHasanaChallengeFirebaseClient(get()) }
    single { KalimatChallengeStore(get()) }
    single { KalimatChallengeFirebaseClient(get()) }
    single { HawqalaChallengeStore(get()) }
    single { HawqalaChallengeFirebaseClient(get()) }
    single { BaqiyatStore(get()) }
    single { BaqiyatFirebaseClient(get(), get()) }
    single { LanguageStore(get()) }
    single { SalawatVariantStore(get()) }
    single { NotificationSettingsStore(get()) }
    single { RankStripPulseStore(get()) }
    single { PremiumStore(get()) }
    single { ReferralStore(get()) }
    single { MilestoneTracker(get()) }
    single { DailyHadithStore(get()) }
    single<RoundResultsRemote> { RoundResultsRemoteDataSource(get()) }
    single { LeagueCache(get()) }
    single { LeagueIntroStore(get()) }
    single { LeagueLayoutStore(get()) }
    single<LeagueRemote> { LeagueRemoteDataSource(get()) }
    single { LeagueRepository(get(), get()) }
    single<LeaguesRemoteConfigReader> { GitLiveLeaguesRemoteConfigReader() }
    single { LeaguesFeatureGate(get()) }
    single { RoundScoreMaskGate(get()) }
    single { MohamedLoversRepository(get(), get(), get(), get(), get(), get()) }
    single { LocalAccountReset(get()) }
    // One link per challenge that keeps a lifetime "total over time" counter, so restoring an
    // account adopts the server's totals instead of republishing this device's zeroes over them.
    single {
        listOf(
            ChallengeLifetimeLink("dhikr", get<DhikrChallengeFirebaseClient>()::fetchUserTotal, get<DhikrChallengeStore>()::restoreLifetime),
            ChallengeLifetimeLink("baqiyat", get<BaqiyatFirebaseClient>()::fetchUserTotal, get<BaqiyatStore>()::restoreLifetime),
            ChallengeLifetimeLink("istighfar", get<IstighfarChallengeFirebaseClient>()::fetchUserTotal, get<IstighfarChallengeStore>()::restoreLifetime),
            ChallengeLifetimeLink("zabad", get<ZabadChallengeFirebaseClient>()::fetchUserTotal, get<ZabadChallengeStore>()::restoreLifetime),
            ChallengeLifetimeLink("quran", get<QuranChallengeFirebaseClient>()::fetchUserTotal, get<QuranChallengeStore>()::restoreLifetime),
            ChallengeLifetimeLink("albaqara", get<AlBaqaraChallengeFirebaseClient>()::fetchUserTotal, get<AlBaqaraChallengeStore>()::restoreLifetime),
            ChallengeLifetimeLink("alfhasana", get<AlfHasanaChallengeFirebaseClient>()::fetchUserTotal, get<AlfHasanaChallengeStore>()::restoreLifetime),
            ChallengeLifetimeLink("ghars", get<GharsChallengeFirebaseClient>()::fetchUserTotal, get<GharsChallengeStore>()::restoreLifetime),
            ChallengeLifetimeLink("hawqala", get<HawqalaChallengeFirebaseClient>()::fetchUserTotal, get<HawqalaChallengeStore>()::restoreLifetime),
        )
    }
    single { AccountRestoreManager(get(), get(), get(), get(), get(), get(), get(), get()) }
    single { createHttpClient() }
    single { HadithRemoteDataSource(get()) }
    single<ExperiencesRemote> { ExperiencesRemoteDataSource(get()) }
    single<ExperiencesApiOrigin> {
        val local = experiencesApiLocalConfig()
        FirebaseExperiencesApiOrigin(
            remoteConfig = GitLiveExperiencesRemoteConfigReader(fetchImmediately = local.fetchImmediately),
            debugOverride = local.debugOverride,
        )
    }
    single<CommunityExperiences> { ExperiencesRepository(get(), get()) }
    single { FriendGroupsFirebaseClient(get(), get()) }
    single { FriendGroupsSessionCache() }
    single { GroupsRepository(get()) }
    single<FriendGroups> { SessionCachedFriendGroups(get<GroupsRepository>(), get()) }
    single { HadithListRepository(get()) }
    single { AhlAdhikrStore(get()) }
    single<AhlAdhikrRemote> { AhlAdhikrRemoteDataSource(get()) }
    single { AhlAdhikrRepository(get(), get()) }
    single { AhlAlfadlStore(get()) }
    single<AhlAlfadlRemote> { AhlAlfadlRemoteDataSource(get()) }
    single { AhlAlfadlRepository(get(), get()) }
    viewModel { MohamedLoversViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { GroupsListViewModel(get(), get()) }
    viewModel { GroupsRankingViewModel(get(), get()) }
    viewModel { params -> GroupDetailViewModel(get(), get(), params.get()) }
    viewModel { DhikrChallengeViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { IstighfarChallengeViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { AlBaqaraChallengeViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { ZabadChallengeViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { GharsChallengeViewModel(get(), get(), get(), get(), get(), get()) }
    single { RajabKhatmaReportStore(get()) }
    single { RajabCompletionsFirebaseClient(get(), get()) } bind RajabWirdCompletionsWriter::class
    viewModel {
        QuranChallengeViewModel(
            get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(),
        )
    }
    viewModel { AlfHasanaChallengeViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { KalimatChallengeViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { HawqalaChallengeViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { BaqiyatViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { AchievementsViewModel(get(), get(), get(), get(), get()) }
    viewModel { AccountBackupViewModel(get()) }
    viewModel {
        ChallengesViewModel(
            get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(),
        )
    }
    viewModel { HadithListViewModel(get()) }
    viewModel { AhlAdhikrViewModel(get()) }
    viewModel { AhlAlfadlViewModel(get()) }
    viewModel { ExperiencesViewModel(get()) }
    single { TenDaysStore(get()) }
    single { TenDaysFirebaseClient(get(), get(), get()) }
    viewModel { TenDaysViewModel(get(), get(), get(), get()) }
    single<TakbeerSoundPlayer> { createTakbeerSoundPlayer() }
    viewModel { TakbeerSessionViewModel(get()) }
    single { RamadanDiaryStore(get()) }
    single<RamadanCommunityRemote> { RamadanCommunityRemoteDataSource(get()) }
    single { RamadanDiaryRepository(get(), get(), get()) }
    viewModel { RamadanDiaryViewModel(get(), get(), get(), get(), get(), get()) }
    single { RamadanPrepNavigator() }
    single { RamadanPrepStore(get()) }
    single { RamadanPrepRemoteDataSource(get()) }
    single { RamadanPrepRepository(get(), get()) }
    viewModel { RamadanPrepViewModel(get(), get()) }
    single { RajabAdhkarStore(get()) }
    single { RajabWirdAttestationStore(get()) }
    single { RajabSadaqaAmountStore(get()) }
    single { RajabSadaqaRepository(get()) }
    single<RajabPrepPrivateMonthTotals> { RajabSadaqaPrivateMonthTotals(get()) }
    single { RajabWirdMonthlyStatsStore(get(), get(), get(), get()) }
    single { RajabMonthlyStatsRemoteDataSource(get()) }
    single { RajabLatestStore(get()) }
    single<RajabLatestRemote> { RajabLatestRemoteDataSource(get()) }
    single { RajabLatestRepository(get(), get()) }
    single { RajabWorksIntroStore(get()) }
    single { RajabMonthCertificateDisplayStore(get()) }
    single { RajabWorksCoachController(get()) }
    single { RajabNavigator() }
    viewModel {
        RajabPrepViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get())
    }
    viewModel { RajabAdhkarViewModel(get(), get(), get()) }
    single { FeaturedAppsStore(get()) }
    single { FeaturedAppsRemoteDataSource(get()) }
    single { FeaturedAppsRepository(get(), get()) }
    single { FeaturedAppsBundledLoader() }
    viewModel { FeaturedAppsViewModel(get(), get<FeaturedAppsBundledLoader>().apps) }
    single { OpensCounterStore(get()) }
    single<OpensCounterRemote> { OpensCounterRemoteDataSource(get()) }
    single { OpensCounterRepository(get(), get()) }
}

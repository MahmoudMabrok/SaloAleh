package tools.mo3ta.salo.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.analytics.AnalyticsManager
import tools.mo3ta.salo.analytics.AppAnalytics
import tools.mo3ta.salo.data.billing.BillingManager
import tools.mo3ta.salo.data.billing.SupportTier
import tools.mo3ta.salo.data.engagement.ChallengesLayoutMode
import tools.mo3ta.salo.data.engagement.ChallengesLayoutStore
import tools.mo3ta.salo.data.hadith.DailyHadithStore
import tools.mo3ta.salo.data.language.LanguageStore
import tools.mo3ta.salo.data.notification.NotificationSettingsStore
import tools.mo3ta.salo.data.opens.OpensCounterRepository
import tools.mo3ta.salo.data.quran.MushafFrameSpacing
import tools.mo3ta.salo.data.quran.MushafPageNumberSize
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.data.quran.MushafStyle
import tools.mo3ta.salo.data.quran.MushafTextSize
import tools.mo3ta.salo.data.salawat.SalawatVariantStore
import tools.mo3ta.salo.data.billing.PremiumStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.*
import tools.mo3ta.salo.notification.NotificationScheduler
import tools.mo3ta.salo.presentation.MohamedLoversViewModel
import tools.mo3ta.salo.ui.areNotificationsEnabled
import tools.mo3ta.salo.ui.canScheduleExactAlarms
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.getAppVersion
import tools.mo3ta.salo.ui.getStoreUrl
import tools.mo3ta.salo.ui.openNotificationSettings
import tools.mo3ta.salo.ui.openStorePage
import tools.mo3ta.salo.ui.quran.mushafReaderAvailable
import tools.mo3ta.salo.ui.requestExactAlarmPermission
import tools.mo3ta.salo.ui.setAppLocale
import tools.mo3ta.salo.ui.shareText
import tools.mo3ta.salo.ui.showPlatformToast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Suppress("UNUSED_PARAMETER")
fun SettingsScreen(
    onBack: () -> Unit,
    showBackButton: Boolean = true,
    onOpenAppGuide: () -> Unit = {},
    onOpenExtensionQr: () -> Unit = {},
    onOpenPaywall: () -> Unit = {},
    onOpenReferral: () -> Unit = {},
    onOpenVoiceDhikr: () -> Unit = {},
    onOpenExperiences: () -> Unit = {},
    onOpenAccountBackup: () -> Unit = {},
) {
    val navigation = rememberSettingsNavigation()
    SettingsSystemBackHandler(navigation)
    val subpage = navigation.subpage
    val setSubpage: (SettingsSubpage?) -> Unit = { navigation.subpage = it }

    val store: NotificationSettingsStore = koinInject()
    val hadithStore: DailyHadithStore = koinInject()
    val sessionStore: MohamedLoversSessionStore = koinInject()
    val viewModel: MohamedLoversViewModel = koinViewModel()
    var dailyEnabled by remember { mutableStateOf(store.dailyEnabled) }
    var fridayEnabled by remember { mutableStateOf(store.fridayEnabled) }
    var eveningEnabled by remember { mutableStateOf(store.eveningEnabled) }
    var hadithOnStartup by remember { mutableStateOf(hadithStore.showOnStartup) }
    var showRankChip by remember { mutableStateOf(store.showRankChip) }
    var dailyGoalHapticEnabled by remember { mutableStateOf(store.dailyGoalCompletionHapticEnabled) }
    var serverRemindersEnabled by remember { mutableStateOf(store.serverRemindersEnabled) }
    var leaderboardNotifsEnabled by remember { mutableStateOf(store.leaderboardNotifsEnabled) }
    var rajabKhatmaCelebrationsEnabled by remember { mutableStateOf(store.rajabKhatmaCelebrationsEnabled) }
    var nicknameText by remember { mutableStateOf(sessionStore.getNickname().orEmpty()) }
    var nicknameEnabled by remember { mutableStateOf(sessionStore.isNicknameEnabled) }

    var notifPermGranted by remember { mutableStateOf(areNotificationsEnabled()) }
    var exactAlarmGranted by remember { mutableStateOf(canScheduleExactAlarms()) }
    val lifecycleOwner = LocalLifecycleOwner.current

    val challengesLayoutStore: ChallengesLayoutStore = koinInject()
    var challengesLayout by remember { mutableStateOf(challengesLayoutStore.layoutMode) }
    val languageStore: LanguageStore = koinInject()
    var selectedLanguage by remember { mutableStateOf(languageStore.language) }
    val mushafPrefs: MushafReaderPreferences = koinInject()
    var mushafStyle by remember { mutableStateOf(mushafPrefs.style) }
    var mushafDark by remember { mutableStateOf(mushafPrefs.darkPaper) }
    val mushafCurl by mushafPrefs.pageCurlFlow.collectAsState()
    val mushafTextSize by mushafPrefs.textSizeFlow.collectAsState()
    val mushafLineSpacing by mushafPrefs.lineSpacingFlow.collectAsState()
    var mushafSpread by remember { mutableStateOf(mushafPrefs.twoPageSpread) }
    var mushafMarks by remember { mutableStateOf(mushafPrefs.divisionMarks) }
    var mushafPageNumber by remember { mutableStateOf(mushafPrefs.pageNumberSize) }
    var mushafFrameSpacing by remember { mutableStateOf(mushafPrefs.frameSpacing) }
    var mushafPageLetters by remember { mutableStateOf(mushafPrefs.showPageLettersAfterCredit) }
    val salawatVariantStore: SalawatVariantStore = koinInject()
    var selectedSalawatVariant by remember { mutableStateOf(salawatVariantStore.variantIndex) }
    val analyticsManager: AnalyticsManager = koinInject()
    val billingManager: BillingManager = koinInject()
    val premiumStore: PremiumStore = koinInject()
    val supporterTier = premiumStore.highestTier
    val enableNotifToast = stringResource(Res.string.settings_enable_notifications_toast)
    val enableExactAlarmToast = stringResource(Res.string.settings_enable_exact_alarm_toast)
    val showMushafSettings = mushafReaderAvailable

    LaunchedEffect(Unit) {
        analyticsManager.logView("SettingsScreen")
    }
    LaunchedEffect(navigation.subpage) {
        if (navigation.subpage != SettingsSubpage.FeaturedApps) {
            navigation.featuredAppId = null
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifPermGranted = areNotificationsEnabled()
                exactAlarmGranted = canScheduleExactAlarms()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    when (subpage) {
        SettingsSubpage.FeaturedApps -> FeaturedAppsScreen(
            selectedAppId = navigation.featuredAppId,
            onSelectedAppIdChange = { navigation.featuredAppId = it },
            onBack = { navigation.popOneLevel() },
        )
        SettingsSubpage.Language -> SettingsCategoryScaffold(
            title = stringResource(Res.string.settings_category_language_title),
            onBack = { navigation.popOneLevel() },
            testTag = "settings_category_language",
        ) {
            LanguageChipRow(
                selectedLanguage = selectedLanguage,
                onLanguageSelected = { lang ->
                    if (lang != selectedLanguage) {
                        selectedLanguage = lang
                        languageStore.language = lang
                        analyticsManager.logAction(AppAnalytics.LANGUAGE_CHANGED, mapOf(AppAnalytics.PARAM_LANG to lang))
                        setAppLocale(lang)
                    }
                },
            )
        }
        SettingsSubpage.Notifications -> SettingsCategoryScaffold(
            title = stringResource(Res.string.settings_notifications_header),
            onBack = { navigation.popOneLevel() },
        ) {
            SettingsNotificationsContent(
                notifPermGranted = notifPermGranted,
                exactAlarmGranted = exactAlarmGranted,
                dailyEnabled = dailyEnabled,
                fridayEnabled = fridayEnabled,
                eveningEnabled = eveningEnabled,
                serverRemindersEnabled = serverRemindersEnabled,
                leaderboardNotifsEnabled = leaderboardNotifsEnabled,
                rajabKhatmaCelebrationsEnabled = rajabKhatmaCelebrationsEnabled,
                enableNotifToast = enableNotifToast,
                enableExactAlarmToast = enableExactAlarmToast,
                store = store,
                viewModel = viewModel,
                onDailyChange = { dailyEnabled = it },
                onFridayChange = { fridayEnabled = it },
                onEveningChange = { eveningEnabled = it },
                onServerRemindersChange = { serverRemindersEnabled = it },
                onLeaderboardNotifsChange = { leaderboardNotifsEnabled = it },
                onRajabKhatmaCelebrationsChange = { rajabKhatmaCelebrationsEnabled = it },
            )
        }
        SettingsSubpage.Content -> SettingsCategoryScaffold(
            title = stringResource(Res.string.settings_content_header),
            onBack = { navigation.popOneLevel() },
        ) {
            SettingToggleRow(
                label = stringResource(Res.string.settings_hadith_on_open),
                subtitle = stringResource(Res.string.settings_hadith_on_open_subtitle),
                checked = hadithOnStartup,
                onToggle = { checked ->
                    hadithOnStartup = checked
                    hadithStore.showOnStartup = checked
                },
            )
            SettingToggleRow(
                label = stringResource(Res.string.settings_show_rank),
                subtitle = stringResource(Res.string.settings_show_rank_subtitle),
                checked = showRankChip,
                onToggle = { checked ->
                    showRankChip = checked
                    store.showRankChip = checked
                },
            )
            SettingToggleRow(
                label = stringResource(Res.string.settings_daily_goal_haptic),
                subtitle = stringResource(Res.string.settings_daily_goal_haptic_subtitle),
                checked = dailyGoalHapticEnabled,
                onToggle = { checked ->
                    dailyGoalHapticEnabled = checked
                    store.dailyGoalCompletionHapticEnabled = checked
                },
            )
            ChallengesLayoutSettingRow(
                selected = challengesLayout,
                onSelected = { mode ->
                    challengesLayout = mode
                    challengesLayoutStore.layoutMode = mode
                },
            )
        }
        SettingsSubpage.Mushaf -> SettingsCategoryScaffold(
            title = stringResource(Res.string.settings_mushaf_header),
            onBack = { navigation.popOneLevel() },
            testTag = "settings_category_mushaf",
        ) {
            MushafSettingsSection(
                style = mushafStyle,
                onStyle = { style ->
                    mushafStyle = style
                    mushafPrefs.style = style
                    val marks = style.divisionMarksByDefault
                    mushafMarks = marks
                    mushafPrefs.divisionMarks = marks
                },
                darkPaper = mushafDark,
                onDarkPaper = { checked ->
                    mushafDark = checked
                    mushafPrefs.darkPaper = checked
                },
                pageCurl = mushafCurl,
                onPageCurl = { checked ->
                    mushafPrefs.pageCurl = checked
                },
                twoPageSpread = mushafSpread,
                onTwoPageSpread = { checked ->
                    mushafSpread = checked
                    mushafPrefs.twoPageSpread = checked
                },
                divisionMarks = mushafMarks,
                onDivisionMarks = { checked ->
                    mushafMarks = checked
                    mushafPrefs.divisionMarks = checked
                },
                showPageLettersAfterCredit = mushafPageLetters,
                onShowPageLettersAfterCredit = { checked ->
                    mushafPageLetters = checked
                    mushafPrefs.showPageLettersAfterCredit = checked
                },
                textSize = mushafTextSize,
                onTextSize = { size ->
                    mushafPrefs.textSize = size
                },
                lineSpacing = mushafLineSpacing,
                onLineSpacing = { spacing ->
                    mushafPrefs.lineSpacing = spacing
                },
                pageNumberSize = mushafPageNumber,
                onPageNumberSize = { size ->
                    mushafPageNumber = size
                    mushafPrefs.pageNumberSize = size
                },
                frameSpacing = mushafFrameSpacing,
                onFrameSpacing = { spacing ->
                    mushafFrameSpacing = spacing
                    mushafPrefs.frameSpacing = spacing
                },
            )
        }
        SettingsSubpage.MyAccount -> SettingsCategoryScaffold(
            title = stringResource(Res.string.settings_hub_section_account),
            onBack = { navigation.popOneLevel() },
            testTag = "settings_category_my_account",
        ) {
            SettingsMyAccountNicknameSection(
                nicknameText = nicknameText,
                onNicknameTextChange = { value ->
                    if (value.length <= 20) {
                        nicknameText = value
                        viewModel.updateNicknameLocal(value.ifBlank { null })
                    }
                },
                nicknameEnabled = nicknameEnabled,
                onNicknameEnabledChange = { checked ->
                    nicknameEnabled = checked
                    viewModel.setNicknameEnabled(checked)
                },
                onCommitNickname = { viewModel.commitNickname() },
            )
            SettingsMyAccountBackupSection(
                onOpenAccountBackup = {
                    analyticsManager.logAction(AppAnalytics.OPEN_ACCOUNT_BACKUP)
                    onOpenAccountBackup()
                },
            )
            SettingsMyAccountSyncSection()
        }
        SettingsSubpage.About -> SettingsCategoryScaffold(
            title = stringResource(Res.string.settings_about_header),
            onBack = { navigation.popOneLevel() },
            testTag = "settings_category_about",
        ) {
            SettingsAboutPromoteSection(
                supportEnabled = billingManager.isEnabled,
                supporterTier = supporterTier,
                onOpenPaywall = onOpenPaywall,
                onOpenReferral = onOpenReferral,
            )
            SettingsAboutInfoSection(
                onOpenAppGuide = onOpenAppGuide,
                selectedSalawatVariant = selectedSalawatVariant,
                onOpenSalawatVariantPicker = { navigation.salawatVariantSheetOpen = true },
            )
            SettingsAboutCommunitySection(
                analyticsManager = analyticsManager,
                onOpenExperiences = onOpenExperiences,
            )
        }
        null -> SettingsHubScaffold(
            showBackButton = showBackButton,
            onBack = onBack,
            showMushafEntry = showMushafSettings,
            onOpenSubpage = setSubpage,
        )
    }

    if (navigation.salawatVariantSheetOpen) {
        SalawatVariantSelectorSheet(
            selectedIndex = selectedSalawatVariant,
            onDismiss = { navigation.salawatVariantSheetOpen = false },
            onSelected = { index ->
                if (index != selectedSalawatVariant) {
                    selectedSalawatVariant = index
                    salawatVariantStore.variantIndex = index
                    analyticsManager.logAction(
                        AppAnalytics.SALAWAT_VARIANT_CHANGED,
                        mapOf(AppAnalytics.PARAM_VARIANT to (index + 1).toString()),
                    )
                }
                navigation.salawatVariantSheetOpen = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsHubScaffold(
    showBackButton: Boolean,
    onBack: () -> Unit,
    showMushafEntry: Boolean,
    onOpenSubpage: (SettingsSubpage) -> Unit,
) {
    val opensCounterRepository = koinInject<OpensCounterRepository>()
    val appOpensCount by opensCounterRepository.views.collectAsState()
    Scaffold(
        modifier = Modifier.testTag("settings_hub"),
        containerColor = Color(0xFF0f0f1a),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.settings_title),
                        color = MohamedLoversPalette.GoldGlow,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.mohamed_lovers_back_cd),
                                tint = MohamedLoversPalette.GoldGlow,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF16213e),
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsHubSectionTitle(stringResource(Res.string.settings_hub_section_app))
            SettingsHubTileGrid(
                modifier = Modifier.testTag("settings_hub_grid"),
                tiles = buildList {
                    add(
                        SettingsHubTileSpec(
                            icon = Icons.Filled.Language,
                            title = stringResource(Res.string.settings_category_language_title),
                            onClick = { onOpenSubpage(SettingsSubpage.Language) },
                        ),
                    )
                    add(
                        SettingsHubTileSpec(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(Res.string.settings_notifications_header),
                            onClick = { onOpenSubpage(SettingsSubpage.Notifications) },
                        ),
                    )
                    add(
                        SettingsHubTileSpec(
                            icon = Icons.Filled.Tune,
                            title = stringResource(Res.string.settings_content_header),
                            onClick = { onOpenSubpage(SettingsSubpage.Content) },
                            testTag = "settings_hub_content",
                        ),
                    )
                    if (showMushafEntry) {
                        add(
                            SettingsHubTileSpec(
                                icon = Icons.Filled.MenuBook,
                                title = stringResource(Res.string.settings_mushaf_header),
                                onClick = { onOpenSubpage(SettingsSubpage.Mushaf) },
                                testTag = "settings_hub_mushaf",
                            ),
                        )
                    }
                },
            )

            SettingsHubSectionTitle(stringResource(Res.string.settings_hub_section_more))
            SettingsHubTileGrid(
                tiles = buildList {
                    add(
                        SettingsHubTileSpec(
                            icon = Icons.Filled.Person,
                            title = stringResource(Res.string.settings_hub_section_account),
                            onClick = { onOpenSubpage(SettingsSubpage.MyAccount) },
                            testTag = "settings_hub_my_account",
                        ),
                    )
                    add(
                        SettingsHubTileSpec(
                            icon = Icons.Filled.Info,
                            title = stringResource(Res.string.settings_about_header),
                            onClick = { onOpenSubpage(SettingsSubpage.About) },
                            testTag = "settings_hub_about",
                        ),
                    )
                    add(
                        SettingsHubTileSpec(
                            icon = Icons.Filled.Apps,
                            title = stringResource(Res.string.settings_featured_apps_title),
                            onClick = { onOpenSubpage(SettingsSubpage.FeaturedApps) },
                            testTag = "settings_hub_featured_apps",
                            highlighted = true,
                        ),
                    )
                },
            )

            appOpensCount?.let { count ->
                Spacer(Modifier.height(4.dp))
                SettingsAppOpensStrip(views = count)
            }
        }
    }
}

@Composable
internal fun SettingsMyAccountNicknameSection(
    nicknameText: String,
    onNicknameTextChange: (String) -> Unit,
    nicknameEnabled: Boolean,
    onNicknameEnabledChange: (Boolean) -> Unit,
    onCommitNickname: () -> Unit,
) {
    SettingsHubSubsectionTitle(stringResource(Res.string.settings_nickname_header))
    OutlinedTextField(
        value = nicknameText,
        onValueChange = onNicknameTextChange,
        label = { Text(stringResource(Res.string.settings_nickname_label)) },
        placeholder = { Text(stringResource(Res.string.settings_nickname_placeholder)) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = MohamedLoversPalette.GoldGlow,
            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
            focusedLabelColor = MohamedLoversPalette.GoldGlow,
            unfocusedLabelColor = Color.White.copy(alpha = 0.5f),
            cursorColor = MohamedLoversPalette.GoldGlow,
            focusedPlaceholderColor = Color.White.copy(alpha = 0.3f),
            unfocusedPlaceholderColor = Color.White.copy(alpha = 0.3f),
        ),
        modifier = Modifier.fillMaxWidth().onFocusChanged { state ->
            if (!state.isFocused) onCommitNickname()
        },
    )
    Spacer(Modifier.height(8.dp))
    SettingToggleRow(
        label = stringResource(Res.string.settings_nickname_show),
        subtitle = stringResource(Res.string.settings_nickname_show_subtitle),
        checked = nicknameEnabled,
        onToggle = onNicknameEnabledChange,
    )
}

@Composable
internal fun SettingsMyAccountBackupSection(onOpenAccountBackup: () -> Unit) {
    SettingsHubSubsectionTitle(stringResource(Res.string.settings_account_header))
    SettingLinkRow(
        label = stringResource(Res.string.settings_account_backup),
        labelColor = MohamedLoversPalette.GoldGlow,
        onClick = onOpenAccountBackup,
    )
}

@Composable
internal fun SettingsMyAccountSyncSection() {
    SettingsHubSubsectionTitle(stringResource(Res.string.settings_sync_header))
    val uriHandler = LocalUriHandler.current
    SettingLinkRow(
        label = stringResource(Res.string.settings_download_chrome_extension),
        onClick = { uriHandler.openUri("https://mahmoudmabrok.github.io/SaloAleh/landing.html#extension") },
    )
}

@Composable
internal fun SettingsAboutInfoSection(
    onOpenAppGuide: () -> Unit,
    selectedSalawatVariant: Int,
    onOpenSalawatVariantPicker: () -> Unit,
) {
    SettingsHubSubsectionTitle(stringResource(Res.string.settings_about_header))
    val uriHandler = LocalUriHandler.current
    SettingLinkRow(
        label = stringResource(Res.string.settings_app_guide),
        onClick = onOpenAppGuide,
    )
    SettingLinkRow(
        label = stringResource(Res.string.settings_privacy_policy),
        onClick = { uriHandler.openUri("https://mahmoudmabrok.github.io/MyDataCenter/policy/salo.html") },
    )
    SalawatVariantButton(
        selectedIndex = selectedSalawatVariant,
        onClick = onOpenSalawatVariantPicker,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.settings_app_version),
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = remember { getAppVersion() },
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 14.sp,
        )
    }
}

@Composable
internal fun SettingsAboutPromoteSection(
    supportEnabled: Boolean,
    supporterTier: SupportTier?,
    onOpenPaywall: () -> Unit,
    onOpenReferral: () -> Unit,
) {
    SettingsHubSubsectionTitle(stringResource(Res.string.settings_about_promote_header))
    if (supportEnabled) {
        if (supporterTier != null) {
            SupporterStatusCard(tier = supporterTier, onClick = onOpenPaywall)
        } else {
            SettingLinkRow(
                label = stringResource(Res.string.settings_support_app),
                labelColor = MohamedLoversPalette.GoldGlow,
                onClick = onOpenPaywall,
            )
        }
    }
    SettingLinkRow(
        label = stringResource(Res.string.settings_share_app),
        onClick = { shareText(getStoreUrl()) },
    )
    SettingLinkRow(
        label = stringResource(Res.string.settings_invite_friends),
        labelColor = MohamedLoversPalette.GoldGlow,
        onClick = onOpenReferral,
    )
}

@Composable
internal fun SettingsAboutCommunitySection(
    analyticsManager: AnalyticsManager,
    onOpenExperiences: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    SettingLinkRow(
        label = stringResource(Res.string.settings_contact_us),
        onClick = { uriHandler.openUri("mailto:mahmoudmabrok3579@gmail.com") },
    )
    SettingLinkRow(
        label = stringResource(Res.string.settings_facebook_page),
        subtitle = stringResource(Res.string.settings_facebook_page_subtitle),
        onClick = {
            analyticsManager.logAction(AppAnalytics.OPEN_FACEBOOK_PAGE)
            uriHandler.openUri(SALO_FACEBOOK_PAGE_URL)
        },
        testTag = "settings_facebook_link",
        leadingIcon = {
            Image(
                painter = painterResource(Res.drawable.ic_facebook),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                contentScale = ContentScale.Fit,
            )
        },
    )
    SettingLinkRow(
        label = stringResource(Res.string.settings_experiences),
        labelColor = MohamedLoversPalette.GoldGlow,
        onClick = {
            analyticsManager.logAction(AppAnalytics.OPEN_EXPERIENCES)
            onOpenExperiences()
        },
    )
    SettingLinkRow(
        label = stringResource(Res.string.settings_open_store_page),
        onClick = { openStorePage() },
    )
}

@Composable
private fun SettingsNotificationsContent(
    notifPermGranted: Boolean,
    exactAlarmGranted: Boolean,
    dailyEnabled: Boolean,
    fridayEnabled: Boolean,
    eveningEnabled: Boolean,
    serverRemindersEnabled: Boolean,
    leaderboardNotifsEnabled: Boolean,
    rajabKhatmaCelebrationsEnabled: Boolean,
    enableNotifToast: String,
    enableExactAlarmToast: String,
    store: NotificationSettingsStore,
    viewModel: MohamedLoversViewModel,
    onDailyChange: (Boolean) -> Unit,
    onFridayChange: (Boolean) -> Unit,
    onEveningChange: (Boolean) -> Unit,
    onServerRemindersChange: (Boolean) -> Unit,
    onLeaderboardNotifsChange: (Boolean) -> Unit,
    onRajabKhatmaCelebrationsChange: (Boolean) -> Unit,
) {
    if (!notifPermGranted) {
        SettingLinkRow(
            label = stringResource(Res.string.settings_notifications_disabled),
            labelColor = Color(0xFFFF6B6B),
            onClick = { openNotificationSettings() },
        )
    }

    if (!exactAlarmGranted) {
        SettingLinkRow(
            label = stringResource(Res.string.settings_exact_alarm_disabled),
            labelColor = Color(0xFFFFC857),
            onClick = { requestExactAlarmPermission() },
        )
    }

    SettingToggleRow(
        label = stringResource(Res.string.settings_daily_reminder),
        subtitle = stringResource(Res.string.settings_daily_reminder_subtitle),
        checked = dailyEnabled,
        onToggle = { checked ->
            if (checked && !notifPermGranted) {
                showPlatformToast(enableNotifToast)
                openNotificationSettings()
            } else {
                onDailyChange(checked)
                store.dailyEnabled = checked
                NotificationScheduler.apply(checked, store.fridayEnabled, store.eveningEnabled)
                if (checked && !exactAlarmGranted) {
                    showPlatformToast(enableExactAlarmToast)
                    requestExactAlarmPermission()
                }
            }
        },
    )

    SettingToggleRow(
        label = stringResource(Res.string.settings_friday_notifications),
        subtitle = stringResource(Res.string.settings_friday_notifications_subtitle),
        checked = fridayEnabled,
        onToggle = { checked ->
            if (checked && !notifPermGranted) {
                showPlatformToast(enableNotifToast)
                openNotificationSettings()
            } else {
                onFridayChange(checked)
                store.fridayEnabled = checked
                NotificationScheduler.apply(store.dailyEnabled, checked, store.eveningEnabled)
                if (checked && !exactAlarmGranted) {
                    showPlatformToast(enableExactAlarmToast)
                    requestExactAlarmPermission()
                }
            }
        },
    )

    SettingToggleRow(
        label = stringResource(Res.string.settings_evening_reminder),
        subtitle = stringResource(Res.string.settings_evening_reminder_subtitle),
        checked = eveningEnabled,
        onToggle = { checked ->
            if (checked && !notifPermGranted) {
                showPlatformToast(enableNotifToast)
                openNotificationSettings()
            } else {
                onEveningChange(checked)
                store.eveningEnabled = checked
                NotificationScheduler.apply(store.dailyEnabled, store.fridayEnabled, checked)
                if (checked && !exactAlarmGranted) {
                    showPlatformToast(enableExactAlarmToast)
                    requestExactAlarmPermission()
                }
            }
        },
    )

    SettingToggleRow(
        label = stringResource(Res.string.settings_server_reminders),
        subtitle = stringResource(Res.string.settings_server_reminders_subtitle),
        checked = serverRemindersEnabled,
        onToggle = { checked ->
            onServerRemindersChange(checked)
            viewModel.setServerRemindersEnabled(checked)
        },
    )

    SettingToggleRow(
        label = stringResource(Res.string.settings_leaderboard_notifs),
        subtitle = stringResource(Res.string.settings_leaderboard_notifs_subtitle),
        checked = leaderboardNotifsEnabled,
        onToggle = { checked ->
            onLeaderboardNotifsChange(checked)
            viewModel.setLeaderboardNotifsEnabled(checked)
        },
    )

    SettingToggleRow(
        label = stringResource(Res.string.settings_rajab_khatma_celebrations),
        subtitle = stringResource(Res.string.settings_rajab_khatma_celebrations_subtitle),
        checked = rajabKhatmaCelebrationsEnabled,
        onToggle = { checked ->
            onRajabKhatmaCelebrationsChange(checked)
            viewModel.setRajabKhatmaCelebrationsEnabled(checked)
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChallengesLayoutSettingRow(
    selected: ChallengesLayoutMode,
    onSelected: (ChallengesLayoutMode) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Text(
            text = stringResource(Res.string.settings_challenges_layout_label),
            color = MohamedLoversPalette.GoldGlow,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        ) {
            listOf(
                ChallengesLayoutMode.LIST to stringResource(Res.string.settings_challenges_layout_list),
                ChallengesLayoutMode.GRID to stringResource(Res.string.settings_challenges_layout_grid),
            ).forEach { (mode, label) ->
                val isSelected = mode == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelected(mode) },
                    label = { Text(label, fontSize = 14.sp) },
                    modifier = Modifier.testTag(
                        if (mode == ChallengesLayoutMode.LIST) {
                            "settings_challenges_layout_list"
                        } else {
                            "settings_challenges_layout_grid"
                        },
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MohamedLoversPalette.GoldGlow.copy(alpha = 0.2f),
                        selectedLabelColor = MohamedLoversPalette.GoldGlow,
                        labelColor = Color.White.copy(alpha = 0.7f),
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = Color.White.copy(alpha = 0.2f),
                        selectedBorderColor = MohamedLoversPalette.GoldGlow.copy(alpha = 0.5f),
                        enabled = true,
                        selected = isSelected,
                    ),
                )
            }
        }
    }
}
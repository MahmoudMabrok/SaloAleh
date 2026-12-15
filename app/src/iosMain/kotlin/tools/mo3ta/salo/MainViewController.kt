package tools.mo3ta.salo

import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.koin.mp.KoinPlatformTools
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNUserNotificationCenter
import tools.mo3ta.salo.data.firebase.MohamedLoversFirebaseClient
import tools.mo3ta.salo.data.notification.NotificationSettingsStore
import tools.mo3ta.salo.data.referral.ReferralStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.data.language.LanguageStore
import tools.mo3ta.salo.di.appModule
import tools.mo3ta.salo.di.iosModule
import tools.mo3ta.salo.notification.NotificationScheduler

fun MainViewController() = ComposeUIViewController(
    configure = {
        val koin = KoinPlatformTools.defaultContext().getOrNull()
            ?: startKoin { modules(appModule, iosModule) }.koin
        val languageStore = koin.get<LanguageStore>()
        val lang = languageStore.language
        platform.Foundation.NSUserDefaults.standardUserDefaults.setObject(listOf(lang), forKey = "AppleLanguages")
        platform.Foundation.NSUserDefaults.standardUserDefaults.synchronize()

        val store = koin.get<NotificationSettingsStore>()

        syncFcmTokenIfNeeded(koin.get(), koin.get())

        println("[MainVC] requesting notification authorization")
        UNUserNotificationCenter.currentNotificationCenter()
            .requestAuthorizationWithOptions(
                UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
            ) { granted, error ->
                println("[MainVC] auth callback — granted=$granted error=${error?.localizedDescription}")
                if (granted) {
                    NotificationScheduler.apply(store.dailyEnabled, store.fridayEnabled, store.eveningEnabled)
                } else {
                    println("[MainVC] permission NOT granted — notifications will not be scheduled")
                }
            }
    },
) { App() }

fun handleReferralUrl(urlString: String) {
    val code = when {
        urlString.startsWith("saloaleh://refer") -> {
            val queryStart = urlString.indexOf("code=")
            if (queryStart == -1) null
            else urlString.substring(queryStart + 5).takeIf { it.isNotBlank() }
        }
        urlString.startsWith("https://kamapp-3b3ac.web.app/refer") -> {
            val queryStart = urlString.indexOf("code=")
            if (queryStart == -1) null
            else urlString.substring(queryStart + 5)
                .substringBefore("&")
                .takeIf { it.isNotBlank() }
        }
        else -> null
    } ?: return

    val koin = KoinPlatformTools.defaultContext().getOrNull() ?: return
    val referralStore = koin.get<ReferralStore>()
    // An already-existing user tapping a referral link is not a referral.
    if (!referralStore.isReferralApplied() && !koin.get<MohamedLoversSessionStore>().hasExistingUserState()) {
        referralStore.savePendingReferralCode(code)
    }
}

private fun syncFcmTokenIfNeeded(
    sessionStore: MohamedLoversSessionStore,
    firebaseClient: MohamedLoversFirebaseClient,
) {
    if (sessionStore.isFcmTokenSynced()) return
    val token = sessionStore.getSavedFcmToken() ?: return
    CoroutineScope(Dispatchers.Default + SupervisorJob()).launch {
        firebaseClient.writeFcmToken(sessionStore.getOrCreateUid(), token).onSuccess {
            sessionStore.setFcmTokenSynced(true)
        }
    }
}

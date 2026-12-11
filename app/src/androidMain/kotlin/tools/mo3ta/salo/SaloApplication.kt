package tools.mo3ta.salo

import android.app.Application
import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import tools.mo3ta.salo.billing.SaloBillingClient
import tools.mo3ta.salo.appcheck.seedFixedDebugSecret
import tools.mo3ta.salo.di.androidModule
import tools.mo3ta.salo.di.appModule
import tools.mo3ta.salo.notification.NotificationChannels
import tools.mo3ta.salo.crash.CrashStartup
import tools.mo3ta.salo.crash.GlobalCrashHandler
import tools.mo3ta.salo.ui.quran.LegacyMushafCleanup

class SaloApplication : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base.withStoredAppLocale())
    }

    override fun onCreate() {
        super.onCreate()
        val crashProcess = isCrashProcess()
        if (!crashProcess) {
            GlobalCrashHandler.install(this, inCrashProcess = false)
        }
        if (crashProcess) {
            AndroidAppContext.init(this)
            initComposeResourcesAndroidContext(this)
            return
        }
        // Ensure Firebase is initialized before App Check, and guard the whole block.
        try {
            FirebaseApp.initializeApp(this)
            val appCheck = FirebaseAppCheck.getInstance()
            if (BuildConfig.DEBUG) {
                // Seed the fixed env-provided secret first: the factory below reads it
                // from storage when it builds the provider, so every debug install
                // exchanges the same registered token.
                seedFixedDebugSecret(FirebaseApp.getInstance(), BuildConfig.APP_CHECK_DEBUG_TOKEN)
                appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
            } else {
                appCheck.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
            }
        } catch (_: Throwable) {
            // App Check can fail with Error, not Exception. Either one was closing the app.
        }
        CrashStartup.flushPendingCrashReport(this)
        AndroidAppContext.init(this)
        if (GlobalContext.getOrNull() == null) {
            startKoin {
                androidContext(this@SaloApplication)
                modules(appModule, androidModule)
            }
        }
        NotificationChannels.createAll(this)
        val billing: SaloBillingClient by inject()
        billing.connect()
        // One time: delete the old image Mushaf's files (images, database) from the phone.
        Thread {
            runCatching { LegacyMushafCleanup.runOnce(this) }
        }.apply { priority = Thread.MIN_PRIORITY }.start()
    }
}

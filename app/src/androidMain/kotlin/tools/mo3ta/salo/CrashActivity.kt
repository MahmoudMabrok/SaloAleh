package tools.mo3ta.salo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import tools.mo3ta.salo.ui.configureSaloSystemBars
import tools.mo3ta.salo.ui.crash.CrashApologyScreen

class CrashActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withStoredAppLocale())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initComposeResourcesAndroidContext(applicationContext)
        configureSaloSystemBars()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                CrashApologyScreen(
                    onReopenApp = {
                        val launch = packageManager.getLaunchIntentForPackage(packageName)
                            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        if (launch != null) startActivity(launch)
                        finishAffinity()
                    },
                    onCloseApp = { finishAffinity() },
                )
            }
        }
    }
}
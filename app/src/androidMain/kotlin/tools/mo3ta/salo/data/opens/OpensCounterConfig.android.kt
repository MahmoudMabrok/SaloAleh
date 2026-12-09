package tools.mo3ta.salo.data.opens

import android.os.Build
import tools.mo3ta.salo.BuildConfig

internal actual fun isOpensCounterFetchEnabled(): Boolean {
    if (BuildConfig.DEBUG) return false
    if (isRobolectricRuntime()) return false
    return true
}

private fun isRobolectricRuntime(): Boolean =
    Build.FINGERPRINT.equals("robolectric", ignoreCase = true) ||
        Build.MANUFACTURER.equals("robolectric", ignoreCase = true)
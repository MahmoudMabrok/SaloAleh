package tools.mo3ta.salo

import android.app.Application
import android.os.Build
import android.content.Context

fun Context.isMainProcess(): Boolean {
    val processName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        Application.getProcessName()
    } else {
        @Suppress("DEPRECATION")
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val pid = android.os.Process.myPid()
        manager.runningAppProcesses?.firstOrNull { it.pid == pid }?.processName
    }
    return processName == packageName
}

fun Context.isCrashProcess(): Boolean {
    val processName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        Application.getProcessName()
    } else {
        @Suppress("DEPRECATION")
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val pid = android.os.Process.myPid()
        manager.runningAppProcesses?.firstOrNull { it.pid == pid }?.processName
    }
    return processName?.endsWith(":crash") == true
}
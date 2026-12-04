package tools.mo3ta.salo.ui

import tools.mo3ta.salo.BuildConfig

/** Robolectric can set this to match release layout in screenshots. */
var ramadanPreviewDebugMenu: Boolean? = null

actual fun isDebugBuild(): Boolean = ramadanPreviewDebugMenu ?: BuildConfig.DEBUG
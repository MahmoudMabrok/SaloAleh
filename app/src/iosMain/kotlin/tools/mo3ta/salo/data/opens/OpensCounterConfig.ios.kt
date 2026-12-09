package tools.mo3ta.salo.data.opens

import kotlin.native.Platform

internal actual fun isOpensCounterFetchEnabled(): Boolean = !Platform.isDebugBinary
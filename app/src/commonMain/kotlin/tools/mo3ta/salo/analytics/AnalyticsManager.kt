package tools.mo3ta.salo.analytics

interface AnalyticsManager {
    fun setUserId(uid: String)
    fun logAction(name: String, params: Map<String, String> = emptyMap())
    fun logView(name: String, params: Map<String, String> = emptyMap())
    fun logCrash(params: Map<String, String> = emptyMap())
}

package tools.mo3ta.salo.domain

/** Deep link + Play Store invite URLs for friend groups. */
object GroupInviteLink {
    const val WEB_HOST = "kamapp-3b3ac.web.app"
    const val WEB_PATH = "/group"
    const val CUSTOM_SCHEME = "saloaleh"
    const val CUSTOM_HOST = "group"
    private const val PLAY_STORE_BASE =
        "https://play.google.com/store/apps/details?id=tools.mo3ta.salo"

    fun webUrl(code: String): String {
        val normalized = normalizeCode(code) ?: return WEB_URL_FALLBACK
        return "https://$WEB_HOST$WEB_PATH?code=$normalized"
    }

    fun playStoreUrl(code: String): String {
        val normalized = normalizeCode(code) ?: return PLAY_STORE_BASE
        return "$PLAY_STORE_BASE&invite=$normalized"
    }

    /**
     * Extracts an invite code from an app link, custom scheme, or Play Store URL.
     * Returns null when the URI is unrelated or the code fails validation.
     */
    fun parseInviteCode(uri: String?): String? {
        if (uri.isNullOrBlank()) return null
        val trimmed = uri.trim()
        if (!looksLikeGroupInvite(trimmed)) return null
        val raw = queryParam(trimmed, "code")
            ?: queryParam(trimmed, "invite")
            ?: return null
        val normalized = normalizeCode(raw) ?: return null
        return normalized.takeIf { isValidInviteCode(it) }
    }

    private const val INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    internal fun isValidInviteCode(code: String): Boolean {
        if (code.length != GroupLimits.INVITE_CODE_LENGTH) return false
        return code.all { INVITE_ALPHABET.indexOf(it) >= 0 }
    }

    private fun looksLikeGroupInvite(uri: String): Boolean {
        if (uri.startsWith("$CUSTOM_SCHEME://$CUSTOM_HOST", ignoreCase = true)) return true
        if (uri.contains(WEB_HOST, ignoreCase = true) && uri.contains(WEB_PATH, ignoreCase = true)) {
            return true
        }
        if (uri.contains("play.google.com", ignoreCase = true) &&
            uri.contains("tools.mo3ta.salo", ignoreCase = true)
        ) {
            return queryParam(uri, "invite") != null
        }
        return false
    }

    private fun normalizeCode(raw: String): String? {
        val code = raw.trim().uppercase().filter { !it.isWhitespace() }
        return code.takeIf { it.isNotEmpty() }
    }

    private fun queryParam(uri: String, name: String): String? {
        val query = uri.substringAfter('?', "").substringBefore('#')
        if (query.isEmpty()) return null
        return query.split('&')
            .mapNotNull { part ->
                val key = part.substringBefore('=')
                if (!key.equals(name, ignoreCase = true)) return@mapNotNull null
                part.substringAfter('=', "")
            }
            .firstOrNull()
            ?.let { decodePercent(it) }
    }

    private fun decodePercent(value: String): String =
        value.replace("+", " ")
            .replace(Regex("%([0-9A-Fa-f]{2})")) { match ->
                match.groupValues[1].toInt(16).toChar().toString()
            }

    const val WEB_URL_FALLBACK = "https://$WEB_HOST$WEB_PATH"
}
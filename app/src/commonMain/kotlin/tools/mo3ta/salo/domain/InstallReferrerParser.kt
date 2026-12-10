package tools.mo3ta.salo.domain

/**
 * Parses the Play Install Referrer string. Referral installs use `referral_code=…`;
 * group invites use `group_<8-char code>` (value of the store `referrer=` param).
 */
object InstallReferrerParser {

    private const val REFERRAL_KEY = "referral_code"
    private const val GROUP_PREFIX = "group_"

    fun extractReferralCode(referrer: String): String? {
        val decoded = decodeReferrer(referrer)
        for (param in decoded.split("&")) {
            val parts = param.split("=", limit = 2)
            if (parts.size == 2 && parts[0] == REFERRAL_KEY) {
                return parts[1].takeIf { it.isNotBlank() }
            }
        }
        return null
    }

    fun extractGroupInviteCode(referrer: String): String? {
        val decoded = decodeReferrer(referrer).trim()
        if (decoded.startsWith(GROUP_PREFIX, ignoreCase = true)) {
            val code = decoded.removePrefix(GROUP_PREFIX).trim().uppercase()
            return code.takeIf { GroupInviteLink.isValidInviteCode(it) }
        }
        return null
    }

    fun playStoreReferrerValue(inviteCode: String): String {
        val normalized = inviteCode.trim().uppercase()
        return "$GROUP_PREFIX$normalized"
    }

    private fun decodeReferrer(referrer: String): String =
        referrer.replace("+", " ")
            .replace(Regex("%([0-9A-Fa-f]{2})")) { match ->
                match.groupValues[1].toInt(16).toChar().toString()
            }
}
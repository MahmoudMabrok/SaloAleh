package tools.mo3ta.salo.domain

/** Hosted referral-link URL shared by every share surface that carries a referral code. */
object ReferralLink {
    private const val WEB_PATH = "/refer"

    fun webUrl(code: String): String {
        val normalized = code.trim().uppercase()
        val base = "https://${GroupInviteLink.WEB_HOST}$WEB_PATH"
        return if (normalized.isEmpty()) base else "$base?code=$normalized"
    }
}

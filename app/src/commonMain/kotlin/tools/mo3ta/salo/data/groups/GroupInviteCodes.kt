package tools.mo3ta.salo.data.groups

import kotlin.random.Random
import tools.mo3ta.salo.domain.GroupLimits

private const val INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

internal object GroupInviteCodes {
    fun newInviteCode(random: Random = Random.Default): String {
        return buildString(GroupLimits.INVITE_CODE_LENGTH) {
            repeat(GroupLimits.INVITE_CODE_LENGTH) {
                append(INVITE_ALPHABET[random.nextInt(INVITE_ALPHABET.length)])
            }
        }
    }

    fun newGroupId(random: Random = Random.Default): String {
        return buildString(16) {
            repeat(8) {
                append(random.nextInt(256).toString(16).padStart(2, '0'))
            }
        }
    }

    fun isValidInviteCode(code: String): Boolean {
        if (code.length != GroupLimits.INVITE_CODE_LENGTH) return false
        return code.all { INVITE_ALPHABET.indexOf(it) >= 0 }
    }
}
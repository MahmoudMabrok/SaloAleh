package tools.mo3ta.salo.domain

/**
 * Pure validation for manual ("record external") entry sheets: resolving the typed/preset count and
 * deciding whether the day's remaining allowance blocks submit.
 */
object ManualEntryCap {

    enum class Error {
        /** No blocking error (empty input, subtract mode, or count within allowance). */
        None,

        /** User entered a positive count but today's manual allowance is already exhausted. */
        AllowanceExhausted,

        /** User entered more than what remains today (including above [absoluteDailyCap]). */
        ExceedsRemaining,
    }

    /** Keeps Western and Arabic-Indic digits for manual count fields. */
    fun filterCountDigits(raw: String): String = buildString {
        raw.forEach { ch ->
            when (ch) {
                in '0'..'9' -> append(ch)
                in '٠'..'٩' -> append('0' + (ch - '٠'))
                in '۰'..'۹' -> append('0' + (ch - '۰'))
            }
        }
    }

    fun resolveCount(selectedPreset: Int?, customDigitsWestern: String): Int =
        selectedPreset ?: customDigitsWestern.trim().toIntOrNull() ?: 0

    /**
     * Cap error for add mode only. Empty or non-positive [count] never produces an error — the sheet
     * should stay quiet until the user actually picks or types an amount.
     */
    fun validateAdd(count: Int, remaining: Int, absoluteDailyCap: Int): Error {
        if (count <= 0) return Error.None
        val safeRemaining = remaining.coerceAtLeast(0)
        if (safeRemaining == 0) return Error.AllowanceExhausted
        if (count > safeRemaining || count > absoluteDailyCap) return Error.ExceedsRemaining
        return Error.None
    }

    /** Limit shown in [Error.ExceedsRemaining] copy — never claims 15k when only 500 remain. */
    fun exceedsMessageLimit(remaining: Int, absoluteDailyCap: Int): Int {
        val safeRemaining = remaining.coerceAtLeast(0)
        return if (safeRemaining == 0) absoluteDailyCap else minOf(safeRemaining, absoluteDailyCap)
    }
}
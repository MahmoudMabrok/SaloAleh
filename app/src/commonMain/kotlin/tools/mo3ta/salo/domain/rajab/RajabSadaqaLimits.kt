package tools.mo3ta.salo.domain.rajab

/** Matches `database.rules.json` cap on `rajab/completions/sadaqah/.../amount`. */
const val RAJAB_SADAQA_AMOUNT_MAX = 10_000_000L

fun Long.coerceRajabSadaqaAmount(): Long = coerceIn(0L, RAJAB_SADAQA_AMOUNT_MAX)
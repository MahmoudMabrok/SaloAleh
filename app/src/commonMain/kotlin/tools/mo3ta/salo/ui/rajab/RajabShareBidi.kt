package tools.mo3ta.salo.ui.rajab

private const val LRI = '\u2066'
private const val PDI = '\u2069'

/** Wraps Latin-heavy display names so they read correctly inside RTL share copy. */
fun embedDisplayNameForShare(name: String): String {
    val hasLatin = name.any { ch ->
        ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9'
    }
    return if (hasLatin) "$LRI$name$PDI" else name
}
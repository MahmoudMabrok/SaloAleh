package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared gold (#C9A227) row tint for premium supporters across leaderboards. */
object SupporterRowColors {
    val Gold = Color(0xFFC9A227)
}

enum class SupporterRowSurface {
    /** Cream / light leaderboard cards — ~12% fill, soft border. */
    Light,
    /** Navy / sky hero cards — slightly stronger fill for contrast. */
    Dark,
}

private fun supporterFill(surface: SupporterRowSurface): Color = when (surface) {
    SupporterRowSurface.Light -> SupporterRowColors.Gold.copy(alpha = 0.12f)
    SupporterRowSurface.Dark -> SupporterRowColors.Gold.copy(alpha = 0.14f)
}

private fun supporterBorder(surface: SupporterRowSurface): Color = when (surface) {
    SupporterRowSurface.Light -> SupporterRowColors.Gold.copy(alpha = 0.32f)
    SupporterRowSurface.Dark -> SupporterRowColors.Gold.copy(alpha = 0.38f)
}

/**
 * Whole-row supporter styling: faint gold fill + thin gold border on [shape].
 *
 * When [isCurrentUser] is true, the row keeps [currentUserFill] / [currentUserBorder] (green
 * on challenge boards, gold on salawat). If the same row is also a supporter, the fill stays
 * the current-user treatment and the border switches to gold so both cues read without clashing.
 */
fun Modifier.supporterRowHighlight(
    shape: Shape,
    isSupporter: Boolean,
    isCurrentUser: Boolean = false,
    currentUserFill: Color = Color.Transparent,
    currentUserBorder: Color = Color.Transparent,
    surface: SupporterRowSurface = SupporterRowSurface.Light,
    borderWidth: Dp = 1.dp,
): Modifier {
    if (!isSupporter && !isCurrentUser) return this

    val fill = when {
        isCurrentUser -> currentUserFill
        isSupporter -> supporterFill(surface)
        else -> Color.Transparent
    }
    val border = when {
        isCurrentUser && isSupporter -> supporterBorder(surface)
        isCurrentUser -> currentUserBorder
        isSupporter -> supporterBorder(surface)
        else -> Color.Transparent
    }

    var mod = this
    if (fill != Color.Transparent) mod = mod.background(fill)
    if (border != Color.Transparent) mod = mod.border(borderWidth, border, shape)
    return mod
}
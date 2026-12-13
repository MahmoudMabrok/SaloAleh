package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import tools.mo3ta.salo.ui.quran.QuranColors

object RajabUiTheme {
    @Composable
    fun pageBackground(): Color =
        if (isSystemInDarkTheme()) Color(0xFF0E1614) else Color(0xFFF2F7F5)

    @Composable
    fun sectionSurface(): Color =
        if (isSystemInDarkTheme()) Color(0xFF162420) else Color(0xFFFFF8EE)

    @Composable
    fun cardSurface(): Color =
        if (isSystemInDarkTheme()) Color(0xFF1C2E28) else Color.White

    @Composable
    fun titleText(): Color =
        if (isSystemInDarkTheme()) Color(0xFFE8F2ED) else Color(0xFF0E3820)

    @Composable
    fun bodyText(): Color =
        if (isSystemInDarkTheme()) Color(0xFFB8C9C0) else Color(0xFF4A6358)

    @Composable
    fun mutedText(): Color =
        if (isSystemInDarkTheme()) Color(0xFF8A9E94) else Color(0xFF6B7C76)

    @Composable
    fun border(): Color =
        if (isSystemInDarkTheme()) QuranColors.LightTeal.copy(alpha = 0.35f)
        else Color(0xFFD8EBE0)

    @Composable
    fun trackColor(): Color =
        if (isSystemInDarkTheme()) Color(0xFF2A3D36) else Color(0xFFD8E8E0)

    @Composable
    fun doneFill(): Color = Color(0xFFE8F5EE).copy(alpha = if (isSystemInDarkTheme()) 0.22f else 1f)

    @Composable
    fun doneText(): Color =
        if (isSystemInDarkTheme()) Color(0xFF9FE0BF) else Color(0xFF1F4D3A)

    @Composable
    fun accent(): Color = QuranColors.LightTeal

    @Composable
    fun hexTop(): Color =
        if (isSystemInDarkTheme()) Color(0xFF2A5C4E) else Color(0xFFB8E4D8)

    @Composable
    fun hexBand(): Color = Color(0xFF2A8F72)

    @Composable
    fun hexLabel(): Color =
        if (isSystemInDarkTheme()) Color(0xFFE2F5EF) else Color(0xFF1A4D40)
}
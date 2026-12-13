package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import tools.mo3ta.salo.ui.rajab.RajabUiTheme

@Composable
fun Modifier.rajabRippleClickable(onClick: () -> Unit): Modifier {
    val accent = RajabUiTheme.accent()
    return then(
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = accent),
            role = Role.Button,
            onClick = onClick,
        ),
    )
}
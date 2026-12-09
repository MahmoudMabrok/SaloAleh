package tools.mo3ta.salo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.OsmaBadgeDefinition
import tools.mo3ta.salo.domain.OSMA_BADGE_CATALOG
import tools.mo3ta.salo.domain.OsmaBadgeId
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.osma_unlock_congrats
import tools.mo3ta.salo.generated.resources.osma_unlock_dismiss
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@Composable
fun OsmaBadgeUnlockDialog(
    badgeId: OsmaBadgeId,
    onDismiss: () -> Unit,
) {
    val def = OSMA_BADGE_CATALOG.first { it.id == badgeId }
    OsmaBadgeUnlockDialogContent(def, onDismiss)
}

@Composable
internal fun OsmaBadgeUnlockDialogContent(
    definition: OsmaBadgeDefinition,
    onDismiss: () -> Unit,
) {
    val title = osmaBadgeTitle(definition)
    val description = osmaBadgeDescription(definition)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MohamedLoversPalette.DeepBlue, RoundedCornerShape(20.dp))
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = definition.emoji, fontSize = 56.sp)
            Text(
                text = stringResource(Res.string.osma_unlock_congrats),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
            )
            Text(
                text = title,
                color = MohamedLoversPalette.Gold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = description,
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MohamedLoversPalette.Gold),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    stringResource(Res.string.osma_unlock_dismiss),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
package tools.mo3ta.salo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.StreakMilestoneNotice
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.achievements_dialog_ok
import tools.mo3ta.salo.generated.resources.ahl_adhikr_milestone_notif_body
import tools.mo3ta.salo.generated.resources.ahl_adhikr_milestone_notif_more
import tools.mo3ta.salo.generated.resources.ahl_adhikr_milestone_notif_title
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import androidx.compose.ui.text.TextStyle

/**
 * Opened when the user taps an Ahl Adhikr streak-milestone push. The names are
 * the ones carried in the FCM data payload for that exact day count.
 */
@Composable
internal fun AhlAdhikrMilestoneDialog(
    notice: StreakMilestoneNotice,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(24.dp, RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(MohamedLoversPalette.SkyTop, MohamedLoversPalette.SkyBottom)
                    ),
                    RoundedCornerShape(18.dp),
                )
                .padding(horizontal = 22.dp, vertical = 28.dp),
        ) {
            Text(
                text = stringResource(Res.string.ahl_adhikr_milestone_notif_title, notice.days),
                color = MohamedLoversPalette.GoldHighlight,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 26.sp,
            )
            Spacer(Modifier.height(10.dp))
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MohamedLoversPalette.GoldBase.copy(alpha = 0.2f))
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(Res.string.ahl_adhikr_milestone_notif_body),
                color = MohamedLoversPalette.GoldGlow,
                fontSize = 15.sp,
                lineHeight = 24.sp,
            )
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                notice.names.forEach { name ->
                    Text(
                        text = name,
                        color = MohamedLoversPalette.GoldGlow,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 26.sp,
                        style = TextStyle(textDirection = TextDirection.Content),
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
                if (notice.omitted > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(Res.string.ahl_adhikr_milestone_notif_more, notice.omitted),
                        color = MohamedLoversPalette.GoldBase,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MohamedLoversPalette.GoldBase,
                    contentColor = MohamedLoversPalette.DeepBlue,
                ),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = stringResource(Res.string.achievements_dialog_ok),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    }
}

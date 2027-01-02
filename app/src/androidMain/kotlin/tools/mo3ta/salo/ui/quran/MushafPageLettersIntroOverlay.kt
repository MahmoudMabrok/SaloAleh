package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.mushaf_page_letters_intro_body
import tools.mo3ta.salo.generated.resources.mushaf_page_letters_intro_ok
import tools.mo3ta.salo.generated.resources.mushaf_page_letters_intro_settings
import tools.mo3ta.salo.generated.resources.mushaf_page_letters_intro_title

internal const val MUSHAF_PAGE_LETTERS_INTRO_TAG = "mushaf_page_letters_intro"

internal fun mushafPageLettersIntroScrim(darkPaper: Boolean): Color =
    Color.Black.copy(alpha = if (darkPaper) 0.55f else 0.45f)

@Composable
internal fun MushafPageLettersIntroCard(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val forest = Color(0xFF1A3D2E)
    val gold = Color(0xFFC9A227)
    val goldSoft = Color(0xFFE8D5A3)

    Surface(
        modifier = modifier.testTag(MUSHAF_PAGE_LETTERS_INTRO_TAG),
        shape = RoundedCornerShape(20.dp),
        color = forest,
    ) {
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(Res.string.mushaf_page_letters_intro_title),
                color = gold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.mushaf_page_letters_intro_body),
                color = goldSoft,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = {
                    onDismiss()
                    onOpenSettings()
                },
                colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = forest),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(Res.string.mushaf_page_letters_intro_settings))
            }
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(Res.string.mushaf_page_letters_intro_ok),
                    color = goldSoft,
                )
            }
        }
    }
}

@Composable
internal fun MushafPageLettersIntroOverlay(
    darkPaper: Boolean,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        MushafPageLettersIntroCard(
            onOpenSettings = onOpenSettings,
            onDismiss = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        )
    }
}
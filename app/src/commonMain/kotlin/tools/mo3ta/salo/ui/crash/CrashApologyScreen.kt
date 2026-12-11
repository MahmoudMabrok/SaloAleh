package tools.mo3ta.salo.ui.crash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.crash_apology_message
import tools.mo3ta.salo.generated.resources.crash_apology_title
import tools.mo3ta.salo.generated.resources.crash_close_app
import tools.mo3ta.salo.generated.resources.crash_reopen_app

private val CrashBackground = Color(0xFF0A1528)
private val CrashGold = Color(0xFFE8D5A3)
private val CrashGoldMuted = Color(0xB3E8D5A3)

@Composable
fun CrashApologyScreen(
    onReopenApp: () -> Unit,
    onCloseApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CrashBackground)
            .padding(horizontal = 28.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.crash_apology_title),
            color = CrashGold,
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.crash_apology_message),
            color = CrashGoldMuted,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(36.dp))
        Button(
            onClick = onReopenApp,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = CrashGold,
                contentColor = CrashBackground,
            ),
        ) {
            Text(stringResource(Res.string.crash_reopen_app))
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onCloseApp,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrashGold),
        ) {
            Text(stringResource(Res.string.crash_close_app))
        }
    }
}
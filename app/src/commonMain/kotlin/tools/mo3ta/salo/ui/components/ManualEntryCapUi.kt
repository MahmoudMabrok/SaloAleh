package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.ManualEntryCap
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.manual_challenge_allowance_exhausted
import tools.mo3ta.salo.generated.resources.manual_challenge_cap_error
import tools.mo3ta.salo.ui.toArabicIndicDigits

internal const val MANUAL_ENTRY_CAP_ERROR_TEST_TAG = "manual_entry_cap_error"

@Composable
internal fun ManualEntryCapErrorBanner(
    capError: ManualEntryCap.Error,
    remaining: Int,
    absoluteDailyCap: Int,
    modifier: Modifier = Modifier,
    testTag: String = MANUAL_ENTRY_CAP_ERROR_TEST_TAG,
    color: Color = Color(0xFFDC503C),
    fontFamily: FontFamily? = null,
) {
    when (capError) {
        ManualEntryCap.Error.AllowanceExhausted -> {
            Text(
                text = stringResource(Res.string.manual_challenge_allowance_exhausted),
                color = color,
                fontSize = 12.sp,
                fontFamily = fontFamily,
                textAlign = TextAlign.Center,
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .testTag(testTag),
            )
        }
        ManualEntryCap.Error.ExceedsRemaining -> {
            val limit = ManualEntryCap.exceedsMessageLimit(remaining, absoluteDailyCap)
            Text(
                text = stringResource(
                    Res.string.manual_challenge_cap_error,
                    formatManualCapLimitForDisplay(limit),
                ),
                color = color,
                fontSize = 12.sp,
                fontFamily = fontFamily,
                textAlign = TextAlign.Center,
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .testTag(testTag),
            )
        }
        ManualEntryCap.Error.None -> Unit
    }
}

@Composable
internal fun formatManualCapLimitForDisplay(limit: Int): String =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) {
        limit.toArabicIndicDigits()
    } else {
        limit.toString()
    }
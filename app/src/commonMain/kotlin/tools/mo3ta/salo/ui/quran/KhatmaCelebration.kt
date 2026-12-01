package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_congrats_days
import tools.mo3ta.salo.generated.resources.khatma_congrats_title
import tools.mo3ta.salo.generated.resources.khatma_dua
import tools.mo3ta.salo.generated.resources.khatma_dua_meaning
import tools.mo3ta.salo.generated.resources.khatma_start_next
import tools.mo3ta.salo.generated.resources.khatma_stat_days
import tools.mo3ta.salo.generated.resources.khatma_stat_pages
import tools.mo3ta.salo.generated.resources.khatma_stat_rate
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.PlatformBackHandler

@Composable
internal fun KhatmaCelebration(
    khatma: KhatmaUi,
    onStartNext: () -> Unit,
    onDismiss: () -> Unit,
) {
    PlatformBackHandler(enabled = true, onBack = onDismiss)
    val current = khatma.history.firstOrNull()
    val days = current?.days ?: khatma.days
    val rate = current?.pagesPerDay ?: "0"
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(QuranColors.Ink.copy(alpha = 0.94f))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.khatma_congrats_title),
            color = QuranColors.Gold,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.khatma_congrats_days, days),
            color = Color.White,
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.khatma_stat_pages, KHATMA_PAGE_COUNT),
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 16.sp,
        )
        Text(
            text = stringResource(Res.string.khatma_stat_days, days),
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 16.sp,
        )
        Text(
            text = stringResource(Res.string.khatma_stat_rate, rate),
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 16.sp,
        )
        Text(
            text = stringResource(Res.string.khatma_dua),
            color = QuranColors.Cream,
            fontSize = 16.sp,
            lineHeight = 28.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
        )
        Text(
            text = stringResource(Res.string.khatma_dua_meaning),
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 13.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Surface(
            onClick = onStartNext,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = QuranColors.Gold,
        ) {
            Text(
                text = stringResource(Res.string.khatma_start_next, khatma.number + 1),
                color = QuranColors.Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            )
        }
    }
}

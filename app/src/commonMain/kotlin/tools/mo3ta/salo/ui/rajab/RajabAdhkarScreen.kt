package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.data.rajab.RajabAdhkarPeriod
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_adhkar_screen_title
import tools.mo3ta.salo.generated.resources.rajab_adhkar_tab_evening
import tools.mo3ta.salo.generated.resources.rajab_adhkar_tab_morning
import tools.mo3ta.salo.presentation.RajabAdhkarViewModel
import tools.mo3ta.salo.presentation.RajabPrepViewModel
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard
import tools.mo3ta.salo.ui.quran.QuranColors

@Composable
fun RajabAdhkarScreen(
    onBack: () -> Unit,
    adhkarViewModel: RajabAdhkarViewModel = koinViewModel(),
    rajabViewModel: RajabPrepViewModel = koinViewModel(),
) {
    val adhkar by adhkarViewModel.state.collectAsStateWithLifecycle()
    val rajab by rajabViewModel.state.collectAsStateWithLifecycle()
    val period = adhkar.period
    val wirdId = if (period == RajabAdhkarPeriod.Morning) RajabWirdId.AdhkarMorning else RajabWirdId.AdhkarEvening
    val objectiveDone = if (period == RajabAdhkarPeriod.Morning) rajab.adhkarMorningDone else rajab.adhkarEveningDone
    val shareAction = rememberRajabWirdShareAction(wirdId)

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .statusBarsPadding()
            .testTag("rajab_adhkar_screen"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            }
            Text(stringResource(Res.string.rajab_adhkar_screen_title), fontWeight = FontWeight.Bold)
        }
        TabRow(selectedTabIndex = if (period == RajabAdhkarPeriod.Morning) 0 else 1) {
            Tab(
                selected = period == RajabAdhkarPeriod.Morning,
                onClick = { adhkarViewModel.selectPeriod(RajabAdhkarPeriod.Morning) },
                text = { Text(stringResource(Res.string.rajab_adhkar_tab_morning)) },
            )
            Tab(
                selected = period == RajabAdhkarPeriod.Evening,
                onClick = { adhkarViewModel.selectPeriod(RajabAdhkarPeriod.Evening) },
                text = { Text(stringResource(Res.string.rajab_adhkar_tab_evening)) },
            )
        }
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DailyWirdCompletionCard(
                badgeLabel = rajabWirdBadgeLabel(wirdId),
                title = rajabWirdTitle(wirdId, rajab.today),
                dateLine = formatRajabWirdDateLine(rajab.today),
                communityCount = rajab.communityCounts[wirdId],
                objectiveDone = objectiveDone,
                attested = rajabViewModel.isAttested(wirdId),
                onAttest = { rajabViewModel.attestWird(wirdId, objectiveDone) },
                onShare = shareAction,
                openChallenge = null,
            )
            adhkar.items.forEach { item ->
                val count = adhkar.counts[item.id] ?: 0
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { adhkarViewModel.tapDhikr(item.id) },
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(item.text, fontSize = 16.sp, lineHeight = 26.sp, color = Color(0xFF1A2E28))
                        Spacer(Modifier.height(8.dp))
                        Text(item.source, fontSize = 12.sp, color = Color(0xFF6B7C76))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${count.toArabicDigits()} / ${item.targetCount.toArabicDigits()}",
                            fontWeight = FontWeight.SemiBold,
                            color = if (count >= item.targetCount) QuranColors.LightTeal else Color(0xFF4A5C56),
                        )
                    }
                }
            }
        }
    }
}
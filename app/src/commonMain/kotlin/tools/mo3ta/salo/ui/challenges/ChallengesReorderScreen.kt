package tools.mo3ta.salo.ui.challenges

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import tools.mo3ta.salo.domain.ChallengesHubOrderIds
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.challenge_albaqara_title
import tools.mo3ta.salo.generated.resources.challenge_baqiyat_title
import tools.mo3ta.salo.generated.resources.challenge_dhikr_title
import tools.mo3ta.salo.generated.resources.challenge_ghars_title
import tools.mo3ta.salo.generated.resources.challenge_hawqala_title
import tools.mo3ta.salo.generated.resources.challenge_istighfar_title
import tools.mo3ta.salo.generated.resources.challenge_kalimat_title
import tools.mo3ta.salo.generated.resources.challenge_zabad_title
import tools.mo3ta.salo.generated.resources.challenge_alf_hasana_title
import tools.mo3ta.salo.generated.resources.challenges_quran_hero_title
import tools.mo3ta.salo.generated.resources.challenges_reorder_reset
import tools.mo3ta.salo.generated.resources.challenges_reorder_save
import tools.mo3ta.salo.generated.resources.challenges_reorder_title
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@Composable
fun ChallengesReorderScreen(
    initialOrder: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit,
    onResetDefault: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var items by remember(initialOrder) { mutableStateOf(initialOrder) }

    val lazyListState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(lazyListState) { from, to ->
        items = items.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HubScreenBrush)
            .statusBarsPadding()
            .testTag("challenges_reorder_screen"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = HubGold,
                    )
                }
                Text(
                    text = stringResource(Res.string.challenges_reorder_title),
                    color = HubGold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = { onSave(items) },
                    modifier = Modifier.testTag("challenges_reorder_save"),
                ) {
                    Text(
                        stringResource(Res.string.challenges_reorder_save),
                        color = MohamedLoversPalette.GoldHighlight,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("challenges_reorder_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items, key = { it }) { id ->
                    ReorderableItem(reorderState, key = id) { isDragging ->
                        ReorderRow(
                            title = stringResource(hubOrderTitleRes(id)),
                            isDragging = isDragging,
                            dragHandleModifier = Modifier.draggableHandle(),
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    onResetDefault()
                    items = ChallengesHubOrderIds.defaultOrder
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("challenges_reorder_reset"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HubGold),
                border = androidx.compose.foundation.BorderStroke(1.dp, HubGold.copy(alpha = 0.35f)),
            ) {
                Text(stringResource(Res.string.challenges_reorder_reset))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ReorderRow(
    title: String,
    isDragging: Boolean,
    dragHandleModifier: Modifier,
) {
    val bg = if (isDragging) HubGold.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = androidx.compose.foundation.BorderStroke(1.dp, HubGold.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                color = Color(0xFFFFF6D2),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = null,
                tint = HubGold.copy(alpha = 0.75f),
                modifier = dragHandleModifier.size(22.dp),
            )
        }
    }
}

private fun hubOrderTitleRes(id: String) = when (id) {
    ChallengesHubOrderIds.QURAN -> Res.string.challenges_quran_hero_title
    ChallengesHubOrderIds.ALBAQARA -> Res.string.challenge_albaqara_title
    "ghars" -> Res.string.challenge_ghars_title
    "zabad" -> Res.string.challenge_zabad_title
    "alf_hasana" -> Res.string.challenge_alf_hasana_title
    "kalimat" -> Res.string.challenge_kalimat_title
    "baqiyat" -> Res.string.challenge_baqiyat_title
    "dhikr" -> Res.string.challenge_dhikr_title
    "hawqala" -> Res.string.challenge_hawqala_title
    "istighfar" -> Res.string.challenge_istighfar_title
    else -> Res.string.challenge_dhikr_title
}
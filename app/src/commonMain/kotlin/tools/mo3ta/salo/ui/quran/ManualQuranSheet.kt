package tools.mo3ta.salo.ui.quran

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.quran.parseMushafPage
import tools.mo3ta.salo.domain.CHALLENGE_MANUAL_DAILY_CAP
import tools.mo3ta.salo.domain.ManualEntryCap
import tools.mo3ta.salo.ui.components.ManualEntryCapErrorBanner
import tools.mo3ta.salo.ui.components.rememberManualEntrySheetSession
import tools.mo3ta.salo.domain.pagesForCount
import tools.mo3ta.salo.domain.pagesForRange
import tools.mo3ta.salo.domain.planKhatmaLog
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_count_empty
import tools.mo3ta.salo.generated.resources.khatma_count_hint
import tools.mo3ta.salo.generated.resources.khatma_from_page
import tools.mo3ta.salo.generated.resources.khatma_juz
import tools.mo3ta.salo.generated.resources.khatma_mode_count
import tools.mo3ta.salo.generated.resources.khatma_mode_range
import tools.mo3ta.salo.generated.resources.khatma_preview_already
import tools.mo3ta.salo.generated.resources.khatma_preview_challenge
import tools.mo3ta.salo.generated.resources.khatma_preview_new
import tools.mo3ta.salo.generated.resources.khatma_range_invalid
import tools.mo3ta.salo.generated.resources.khatma_subtract_keeps
import tools.mo3ta.salo.generated.resources.khatma_to_page
import tools.mo3ta.salo.generated.resources.manual_mode_subtract
import tools.mo3ta.salo.generated.resources.manual_quran_count
import tools.mo3ta.salo.generated.resources.manual_quran_enter_count
import tools.mo3ta.salo.generated.resources.manual_quran_submit
import tools.mo3ta.salo.generated.resources.khatma_log_subtitle
import tools.mo3ta.salo.generated.resources.khatma_log_submit
import tools.mo3ta.salo.generated.resources.khatma_log_title
import tools.mo3ta.salo.generated.resources.khatma_log_count_prompt
import tools.mo3ta.salo.generated.resources.khatma_preview_khatma_line
import tools.mo3ta.salo.data.quran.MushafPagePlace
import tools.mo3ta.salo.generated.resources.khatma_preview_total
import tools.mo3ta.salo.data.quran.MushafPageIndex
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.generated.resources.manual_quran_witness
import tools.mo3ta.salo.generated.resources.manual_subtract_hint
import tools.mo3ta.salo.generated.resources.manual_subtract_submit

internal enum class ManualQuranLogMode { Range, Count, Subtract }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ManualQuranSheet(
    isOpen: Boolean,
    remaining: Int = CHALLENGE_MANUAL_DAILY_CAP,
    lastPage: Int?,
    readPages: Set<Int>,
    onDismiss: () -> Unit,
    onSubmitPages: (List<Int>) -> Unit,
    onSubtract: (Int) -> Unit = {},
) {
    val sheetSession = rememberManualEntrySheetSession(isOpen)
    if (!isOpen) return

    key(sheetSession) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = QuranColors.Cream,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            ManualQuranSheetContent(
                remaining = remaining,
                lastPage = lastPage,
                readPages = readPages,
                witnessChecked = false,
                onDismiss = onDismiss,
                onSubmitPages = onSubmitPages,
                onSubtract = onSubtract,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PageField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    place: MushafPagePlace? = null,
    placeholder: String? = null,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, color = QuranColors.Muted, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 2.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(1.5.dp, if (value.isNotBlank()) QuranColors.Teal else QuranColors.Stroke, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = placeholder?.let { hint ->
                    { Text(hint, color = QuranColors.Muted.copy(alpha = 0.6f), fontSize = 14.sp) }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                textStyle = TextStyle(color = QuranColors.Ink, fontSize = 24.sp, fontWeight = FontWeight.Black),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = QuranColors.Teal,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            place?.let {
                Text(
                    "${it.surahName} · ${stringResource(Res.string.khatma_juz, it.juz)}",
                    color = QuranColors.Muted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun Note(text: String, color: Color) {
    Text(
        text = text,
        color = color,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        lineHeight = 20.sp,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun WitnessRow(checked: Boolean, onToggle: () -> Unit) {
    val background by animateColorAsState(
        targetValue = if (checked) QuranColors.Teal.copy(alpha = 0.1f) else Color(0xFFDC503C).copy(alpha = 0.08f),
        animationSpec = tween(300),
    )
    val border by animateColorAsState(
        targetValue = if (checked) QuranColors.LightTeal.copy(alpha = 0.5f) else Color(0xFFDC503C).copy(alpha = 0.3f),
        animationSpec = tween(300),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(2.dp, if (checked) QuranColors.Teal else QuranColors.Stroke, RoundedCornerShape(6.dp))
                .then(if (checked) Modifier.background(QuranColors.Teal) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Text(text = "✓", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.W700)
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(Res.string.manual_quran_witness),
            color = QuranColors.Ink,
            fontSize = 14.sp,
            lineHeight = 24.sp,
        )
    }
}

@Composable
private fun SubmitBar(enabled: Boolean, subtract: Boolean, onClick: () -> Unit) {
    val start = if (subtract) Color(0xFFE07A5F) else QuranColors.Gold
    val end = if (subtract) Color(0xFFB23A2A) else QuranColors.GoldDeep
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(start.copy(alpha = if (enabled) 1f else 0.35f), end.copy(alpha = if (enabled) 1f else 0.35f))))
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(if (subtract) Res.string.manual_subtract_submit else Res.string.manual_quran_submit),
            color = if (enabled) Color.White else QuranColors.Muted,
            fontSize = 18.sp,
            fontWeight = FontWeight.W700,
        )
    }
}

@Composable
private fun ModeToggle(mode: ManualQuranLogMode, onModeChange: (ManualQuranLogMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFE3EFE9))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ModeChip(stringResource(Res.string.khatma_mode_range), mode == ManualQuranLogMode.Range, Modifier.weight(1f)) {
            onModeChange(ManualQuranLogMode.Range)
        }
        ModeChip(stringResource(Res.string.khatma_mode_count), mode == ManualQuranLogMode.Count, Modifier.weight(1f)) {
            onModeChange(ManualQuranLogMode.Count)
        }
        ModeChip(stringResource(Res.string.manual_mode_subtract), mode == ManualQuranLogMode.Subtract, Modifier.weight(1f)) {
            onModeChange(ManualQuranLogMode.Subtract)
        }
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) Color.White else Color.Transparent, tween(200))
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) QuranColors.Ink else QuranColors.Muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
        )
    }
}

@Composable
private fun PreviewCard(total: Int, newCount: Int, repeatCount: Int, readCount: Int, nextRead: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, QuranColors.Stroke, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        PreviewRow(
            stringResource(Res.string.khatma_preview_total, total),
            total.toString(),
        )
        PreviewRow(stringResource(Res.string.khatma_preview_new, newCount), "+$newCount", QuranColors.Gold, QuranColors.Gold)
        PreviewRow(stringResource(Res.string.khatma_preview_already, repeatCount), repeatCount.toString(), QuranColors.LightTeal, QuranColors.LightTeal)
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(newCount.coerceAtMost(20)) {
                Box(Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(3.dp)).background(QuranColors.Gold))
            }
            repeat(repeatCount.coerceAtMost(20)) {
                Box(Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(3.dp)).background(QuranColors.LightTeal))
            }
        }
        PreviewRow(
            stringResource(Res.string.khatma_preview_khatma_line, readCount, nextRead, KHATMA_PAGE_COUNT),
            "",
            showValue = false,
        )
    }
}

@Composable
private fun PreviewRow(label: String, value: String, dot: Color = QuranColors.Muted, valueColor: Color = QuranColors.Ink, showValue: Boolean = true) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(dot))
            Text(label, color = QuranColors.Ink, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 7.dp))
        }
        if (showValue) {
            Text(value, color = valueColor, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
internal fun ManualQuranSheetContent(
    remaining: Int,
    lastPage: Int?,
    readPages: Set<Int>,
    initialMode: ManualQuranLogMode = ManualQuranLogMode.Range,
    initialFrom: String = "",
    initialTo: String = "",
    initialCount: String = "",
    witnessChecked: Boolean = false,
    onDismiss: () -> Unit,
    onSubmitPages: (List<Int>) -> Unit,
    onSubtract: (Int) -> Unit,
) {
    val safeRemaining = remaining.coerceAtLeast(0)
    var mode by remember { mutableStateOf(initialMode) }
    var fromText by remember { mutableStateOf(initialFrom) }
    var toText by remember { mutableStateOf(initialTo) }
    var countText by remember { mutableStateOf(initialCount) }
    var witness by remember { mutableStateOf(witnessChecked) }
    val fromPage = parseMushafPage(fromText)
    val toPage = parseMushafPage(toText)
    val count = countText.toIntOrNull() ?: 0
    val rangePages = if (fromPage != null && toPage != null) pagesForRange(fromPage, toPage) else null
    val rangeInvalid = fromText.isNotBlank() && toText.isNotBlank() && rangePages == null
    val countPages = if (count > 0) pagesForCount(lastPage, count) else emptyList()
    val countEmpty = count > 0 && countPages.isEmpty()
    val requested = when (mode) {
        ManualQuranLogMode.Range -> rangePages.orEmpty()
        ManualQuranLogMode.Count -> countPages
        ManualQuranLogMode.Subtract -> emptyList()
    }
    val plan = planKhatmaLog(requested, readPages, safeRemaining)
    val capError = when (mode) {
        ManualQuranLogMode.Subtract -> ManualEntryCap.Error.None
        else -> ManualEntryCap.validateAdd(requested.size, safeRemaining, CHALLENGE_MANUAL_DAILY_CAP)
    }
    val canSubmit = when (mode) {
        ManualQuranLogMode.Subtract -> count > 0
        else -> witness && plan.challengeCount > 0 && capError == ManualEntryCap.Error.None
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.width(44.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(QuranColors.Track).align(Alignment.CenterHorizontally))
        Text(stringResource(Res.string.khatma_log_title), color = QuranColors.Ink, fontSize = 19.sp, fontWeight = FontWeight.Black)
        Text(stringResource(Res.string.khatma_log_subtitle), color = QuranColors.Muted, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        ModeToggle(mode = mode, onModeChange = { mode = it })
        when (mode) {
            ManualQuranLogMode.Range -> {
                PageField(stringResource(Res.string.khatma_from_page), fromText, { fromText = digitsOnly(it) }, fromPage?.let { MushafPageIndex.place(it) })
                PageField(stringResource(Res.string.khatma_to_page), toText, { toText = digitsOnly(it) }, toPage?.let { MushafPageIndex.place(it) })
                if (rangeInvalid) Note(stringResource(Res.string.khatma_range_invalid), Color(0xFFDC503C))
            }
            ManualQuranLogMode.Count -> {
                PageField(stringResource(Res.string.khatma_log_count_prompt), countText, { countText = digitsOnly(it) })
                Note(stringResource(Res.string.khatma_count_hint, (lastPage ?: 0) + 1), QuranColors.Muted)
                if (countEmpty) Note(stringResource(Res.string.khatma_count_empty), Color(0xFFDC503C))
            }
            ManualQuranLogMode.Subtract -> {
                PageField(stringResource(Res.string.manual_quran_count), countText, { countText = digitsOnly(it) })
                Note(stringResource(Res.string.manual_subtract_hint), QuranColors.Muted)
                Note(stringResource(Res.string.khatma_subtract_keeps), QuranColors.Muted)
            }
        }
        if (mode != ManualQuranLogMode.Subtract && plan.challengeCount > 0) {
            PreviewCard(plan.challengeCount, plan.newForKhatma, plan.alreadyRead, readPages.size, readPages.size + plan.newForKhatma)
        }
        ManualEntryCapErrorBanner(
            capError = capError,
            remaining = safeRemaining,
            absoluteDailyCap = CHALLENGE_MANUAL_DAILY_CAP,
        )
        if (mode != ManualQuranLogMode.Subtract) WitnessRow(checked = witness, onToggle = { witness = !witness })
        KhatmaPrimaryButton(
            label = stringResource(if (mode == ManualQuranLogMode.Subtract) Res.string.manual_subtract_submit else Res.string.khatma_log_submit, plan.challengeCount.coerceAtLeast(count)),
            onClick = {
                if (mode == ManualQuranLogMode.Subtract) onSubtract(count) else onSubmitPages(plan.pages)
            },
            modifier = Modifier.fillMaxWidth(),
            gold = false,
        )
    }
}

private fun digitsOnly(raw: String): String = buildString {
    for (ch in raw) {
        val mapped = when (ch) {
            in '٠'..'٩' -> '0' + (ch - '٠')
            in '۰'..'۹' -> '0' + (ch - '۰')
            else -> ch
        }
        if (mapped.isDigit()) append(mapped)
    }
}

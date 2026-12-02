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
import tools.mo3ta.salo.domain.pagesForCount
import tools.mo3ta.salo.domain.pagesForRange
import tools.mo3ta.salo.domain.planKhatmaLog
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_count_empty
import tools.mo3ta.salo.generated.resources.khatma_count_hint
import tools.mo3ta.salo.generated.resources.khatma_from_page
import tools.mo3ta.salo.generated.resources.khatma_mode_count
import tools.mo3ta.salo.generated.resources.khatma_mode_range
import tools.mo3ta.salo.generated.resources.khatma_preview_already
import tools.mo3ta.salo.generated.resources.khatma_preview_challenge
import tools.mo3ta.salo.generated.resources.khatma_preview_new
import tools.mo3ta.salo.generated.resources.khatma_range_invalid
import tools.mo3ta.salo.generated.resources.khatma_subtract_keeps
import tools.mo3ta.salo.generated.resources.khatma_to_page
import tools.mo3ta.salo.generated.resources.manual_challenge_cap_error
import tools.mo3ta.salo.generated.resources.manual_mode_subtract
import tools.mo3ta.salo.generated.resources.manual_quran_count
import tools.mo3ta.salo.generated.resources.manual_quran_enter_count
import tools.mo3ta.salo.generated.resources.manual_quran_submit
import tools.mo3ta.salo.generated.resources.manual_quran_subtitle
import tools.mo3ta.salo.generated.resources.manual_quran_title
import tools.mo3ta.salo.generated.resources.manual_quran_witness
import tools.mo3ta.salo.generated.resources.manual_subtract_hint
import tools.mo3ta.salo.generated.resources.manual_subtract_submit

private enum class QuranLogMode { Range, Count, Subtract }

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
    if (!isOpen) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var mode by remember { mutableStateOf(QuranLogMode.Range) }
    var fromText by remember { mutableStateOf("") }
    var toText by remember { mutableStateOf("") }
    var countText by remember { mutableStateOf("") }
    var witnessChecked by remember { mutableStateOf(false) }

    val fromPage = parseMushafPage(fromText)
    val toPage = parseMushafPage(toText)
    val count = countText.toIntOrNull() ?: 0
    val rangePages = if (fromPage != null && toPage != null) pagesForRange(fromPage, toPage) else null
    val rangeInvalid = fromText.isNotBlank() && toText.isNotBlank() && rangePages == null
    val countPages = if (count > 0) pagesForCount(lastPage, count) else emptyList()
    val countEmpty = count > 0 && countPages.isEmpty()
    val requested = when (mode) {
        QuranLogMode.Range -> rangePages.orEmpty()
        QuranLogMode.Count -> countPages
        QuranLogMode.Subtract -> emptyList()
    }
    val plan = planKhatmaLog(requested, readPages, remaining)
    val exceedsCap = mode != QuranLogMode.Subtract && requested.size > remaining
    val canSubmit = when (mode) {
        QuranLogMode.Subtract -> count > 0
        else -> witnessChecked && plan.challengeCount > 0
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = QuranColors.Cream,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(QuranColors.Stroke)
                    .align(Alignment.CenterHorizontally),
            )
            Text(
                text = stringResource(Res.string.manual_quran_title),
                color = QuranColors.Ink,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(Res.string.manual_quran_subtitle),
                color = QuranColors.Muted,
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.fillMaxWidth(),
            )
            ModeToggle(mode = mode, onModeChange = { mode = it })
            when (mode) {
                QuranLogMode.Range -> {
                    PageField(
                        label = stringResource(Res.string.khatma_from_page),
                        value = fromText,
                        onValueChange = { fromText = digitsOnly(it) },
                    )
                    PageField(
                        label = stringResource(Res.string.khatma_to_page),
                        value = toText,
                        onValueChange = { toText = digitsOnly(it) },
                    )
                    if (rangeInvalid) {
                        Note(stringResource(Res.string.khatma_range_invalid), Color(0xFFDC503C))
                    }
                }
                QuranLogMode.Count -> {
                    PageField(
                        label = stringResource(Res.string.manual_quran_count),
                        value = countText,
                        onValueChange = { countText = digitsOnly(it) },
                        placeholder = stringResource(Res.string.manual_quran_enter_count),
                    )
                    Note(
                        stringResource(Res.string.khatma_count_hint, (lastPage ?: 0) + 1),
                        QuranColors.Muted,
                    )
                    if (countEmpty) Note(stringResource(Res.string.khatma_count_empty), Color(0xFFDC503C))
                }
                QuranLogMode.Subtract -> {
                    PageField(
                        label = stringResource(Res.string.manual_quran_count),
                        value = countText,
                        onValueChange = { countText = digitsOnly(it) },
                        placeholder = stringResource(Res.string.manual_quran_enter_count),
                    )
                    Note(stringResource(Res.string.manual_subtract_hint), QuranColors.Muted)
                    Note(stringResource(Res.string.khatma_subtract_keeps), QuranColors.Muted)
                }
            }
            if (mode != QuranLogMode.Subtract && plan.challengeCount > 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(QuranColors.Gold.copy(alpha = 0.15f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.khatma_preview_challenge, plan.challengeCount),
                        color = QuranColors.Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = stringResource(Res.string.khatma_preview_new, plan.newForKhatma),
                        color = QuranColors.Teal,
                        fontSize = 13.sp,
                    )
                    Text(
                        text = stringResource(Res.string.khatma_preview_already, plan.alreadyRead),
                        color = QuranColors.Muted,
                        fontSize = 13.sp,
                    )
                }
            }
            if (exceedsCap) {
                Note(
                    stringResource(Res.string.manual_challenge_cap_error, CHALLENGE_MANUAL_DAILY_CAP),
                    Color(0xFFDC503C),
                )
            }
            if (mode != QuranLogMode.Subtract) {
                WitnessRow(checked = witnessChecked, onToggle = { witnessChecked = !witnessChecked })
            }
            SubmitBar(
                enabled = canSubmit,
                subtract = mode == QuranLogMode.Subtract,
                onClick = {
                    if (mode == QuranLogMode.Subtract) onSubtract(count) else onSubmitPages(plan.pages)
                },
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
    placeholder: String? = null,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, color = QuranColors.Muted, fontSize = 14.sp, modifier = Modifier.width(88.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder?.let { hint ->
                {
                    Text(hint, color = QuranColors.Muted.copy(alpha = 0.6f), fontSize = 14.sp)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            textStyle = TextStyle(
                color = QuranColors.Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = QuranColors.Teal,
                unfocusedBorderColor = QuranColors.Stroke,
                cursorColor = QuranColors.Teal,
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f),
        )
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
private fun ModeToggle(mode: QuranLogMode, onModeChange: (QuranLogMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(QuranColors.Teal.copy(alpha = 0.05f))
            .border(1.dp, QuranColors.Stroke, RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        ModeChip(stringResource(Res.string.khatma_mode_range), mode == QuranLogMode.Range, QuranColors.Teal, Modifier.weight(1f)) {
            onModeChange(QuranLogMode.Range)
        }
        ModeChip(stringResource(Res.string.khatma_mode_count), mode == QuranLogMode.Count, QuranColors.Teal, Modifier.weight(1f)) {
            onModeChange(QuranLogMode.Count)
        }
        ModeChip(stringResource(Res.string.manual_mode_subtract), mode == QuranLogMode.Subtract, Color(0xFFB23A2A), Modifier.weight(1f)) {
            onModeChange(QuranLogMode.Subtract)
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) selectedColor else Color.Transparent,
        animationSpec = tween(200),
    )
    Box(
        modifier = modifier.clip(RoundedCornerShape(10.dp)).background(bg).clickable(onClick = onClick).padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else QuranColors.Muted,
            fontSize = 14.sp,
            fontWeight = FontWeight.W700,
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

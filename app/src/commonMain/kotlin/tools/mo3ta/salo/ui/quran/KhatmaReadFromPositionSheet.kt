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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.quran.MushafPageIndex
import tools.mo3ta.salo.data.quran.parseMushafPage
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_page_invalid
import tools.mo3ta.salo.generated.resources.khatma_read_position_mode_page
import tools.mo3ta.salo.generated.resources.khatma_read_position_mode_surah
import tools.mo3ta.salo.generated.resources.khatma_read_position_open
import tools.mo3ta.salo.generated.resources.khatma_read_position_page_label
import tools.mo3ta.salo.generated.resources.khatma_read_position_surah_starts
import tools.mo3ta.salo.generated.resources.khatma_read_position_title

private enum class ReadPositionMode { Page, Surah }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KhatmaReadFromPositionSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onOpenPage: (Int) -> Unit,
) {
    if (!isOpen) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = QuranColors.Cream,
        dragHandle = null,
    ) {
        KhatmaReadFromPositionPanel(onDismiss = onDismiss, onOpenPage = onOpenPage)
    }
}

@Composable
internal fun KhatmaReadFromPositionPanel(
    onDismiss: () -> Unit,
    onOpenPage: (Int) -> Unit,
) {
    var mode by remember { mutableStateOf(ReadPositionMode.Page) }
    var pageText by remember { mutableStateOf("") }
    var selectedSurah by remember { mutableIntStateOf(0) }

    val parsedPage = parseMushafPage(pageText)
    val pageInvalid = pageText.isNotBlank() && parsedPage == null
    val canConfirm = when (mode) {
        ReadPositionMode.Page -> parsedPage != null
        ReadPositionMode.Surah -> selectedSurah in 1..MushafPageIndex.surahs.size
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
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
            text = stringResource(Res.string.khatma_read_position_title),
            color = QuranColors.Ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        ReadPositionModeToggle(mode = mode, onModeChange = { mode = it })
        when (mode) {
            ReadPositionMode.Page -> {
                ReadPositionPageField(
                    value = pageText,
                    onValueChange = { pageText = digitsOnly(it) },
                )
                if (pageInvalid) {
                    ReadPositionNote(stringResource(Res.string.khatma_page_invalid), Color(0xFFDC503C))
                }
            }
            ReadPositionMode.Surah -> {
                SurahPickerList(
                    selected = selectedSurah,
                    onSelect = { selectedSurah = it.number },
                )
            }
        }
        ReadPositionSubmitBar(
            enabled = canConfirm,
            onClick = {
                val page = when (mode) {
                    ReadPositionMode.Page -> parsedPage!!
                    ReadPositionMode.Surah -> {
                        MushafPageIndex.surahs.first { it.number == selectedSurah }.startPage
                    }
                }
                onOpenPage(page)
                onDismiss()
            },
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ReadPositionModeToggle(mode: ReadPositionMode, onModeChange: (ReadPositionMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(QuranColors.Teal.copy(alpha = 0.05f))
            .border(1.dp, QuranColors.Stroke, RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        ReadPositionChip(
            label = stringResource(Res.string.khatma_read_position_mode_page),
            selected = mode == ReadPositionMode.Page,
            modifier = Modifier.weight(1f),
        ) { onModeChange(ReadPositionMode.Page) }
        ReadPositionChip(
            label = stringResource(Res.string.khatma_read_position_mode_surah),
            selected = mode == ReadPositionMode.Surah,
            modifier = Modifier.weight(1f),
        ) { onModeChange(ReadPositionMode.Surah) }
    }
}

@Composable
private fun ReadPositionChip(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) QuranColors.Teal else Color.Transparent,
        animationSpec = tween(200),
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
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

@Composable
private fun ReadPositionPageField(value: String, onValueChange: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(Res.string.khatma_read_position_page_label),
            color = QuranColors.Muted,
            fontSize = 14.sp,
            modifier = Modifier.width(88.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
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
private fun SurahPickerList(selected: Int, onSelect: (tools.mo3ta.salo.data.quran.MushafSurah) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, QuranColors.Stroke, RoundedCornerShape(12.dp)),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        items(MushafPageIndex.surahs, key = { it.number }) { surah ->
            val picked = surah.number == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (picked) QuranColors.Gold.copy(alpha = 0.2f) else Color.Transparent)
                    .clickable { onSelect(surah) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = surah.number.toString(),
                        color = QuranColors.GoldDeep,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(32.dp),
                    )
                    Text(
                        text = surah.nameArabic,
                        color = QuranColors.Ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Text(
                    text = stringResource(Res.string.khatma_read_position_surah_starts, surah.startPage),
                    color = QuranColors.Muted,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun ReadPositionNote(text: String, color: Color) {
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
private fun ReadPositionSubmitBar(enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        QuranColors.Gold.copy(alpha = if (enabled) 1f else 0.35f),
                        QuranColors.GoldDeep.copy(alpha = if (enabled) 1f else 0.35f),
                    ),
                ),
            )
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.khatma_read_position_open),
            color = if (enabled) Color.White else QuranColors.Muted,
            fontSize = 18.sp,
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
package tools.mo3ta.salo.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.billing.SupportTier
import tools.mo3ta.salo.data.quran.MushafFrameSpacing
import tools.mo3ta.salo.data.quran.MushafLineSpacing
import tools.mo3ta.salo.data.quran.MushafPageNumberSize
import tools.mo3ta.salo.data.quran.MushafStyle
import tools.mo3ta.salo.data.quran.MushafTextSize
import tools.mo3ta.salo.data.salawat.SalawatVariants
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.*
import tools.mo3ta.salo.ui.formatLongArabicIndicGrouped
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

internal enum class SettingsSubpage {
    Language,
    Notifications,
    Content,
    Mushaf,
    MyAccount,
    About,
    FeaturedApps,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsCategoryScaffold(
    title: String,
    onBack: () -> Unit,
    testTag: String? = null,
    content: @Composable () -> Unit,
) {
    val scaffoldModifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
    androidx.compose.material3.Scaffold(
        modifier = scaffoldModifier,
        containerColor = Color(0xFF0f0f1a),
        topBar = {
            SettingsSubpageTopBar(title = title, onBack = onBack)
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsSubpageTopBar(
    title: String,
    onBack: () -> Unit,
) {
    androidx.compose.material3.TopAppBar(
        title = {
            Text(
                text = title,
                color = MohamedLoversPalette.GoldGlow,
                fontWeight = FontWeight.Bold,
            )
        },
        navigationIcon = {
            androidx.compose.material3.IconButton(onClick = onBack, modifier = Modifier.testTag("settings_subpage_back")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.mohamed_lovers_back_cd),
                    tint = MohamedLoversPalette.GoldGlow,
                )
            }
        },
        colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF16213e),
        ),
    )
}

@Composable
internal fun SettingsHubSectionTitle(title: String) {
    Text(
        text = title,
        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.85f),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp, start = 4.dp),
    )
}

@Composable
internal fun SettingsHubSubsectionTitle(title: String) {
    Text(
        text = title,
        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.75f),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 6.dp, start = 2.dp),
    )
}

internal data class SettingsHubTileSpec(
    val icon: ImageVector,
    val title: String,
    val onClick: () -> Unit,
    val testTag: String? = null,
    val highlighted: Boolean = false,
)

@Composable
internal fun SettingsHubTileGrid(
    tiles: List<SettingsHubTileSpec>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        tiles.chunked(2).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (rowTiles.size == 1) {
                    SettingsHubTile(
                        icon = rowTiles[0].icon,
                        title = rowTiles[0].title,
                        onClick = rowTiles[0].onClick,
                        highlighted = rowTiles[0].highlighted,
                        testTag = rowTiles[0].testTag,
                        modifier = Modifier.weight(0.5f),
                    )
                    Spacer(Modifier.weight(0.5f))
                } else {
                    rowTiles.forEach { spec ->
                        SettingsHubTile(
                            icon = spec.icon,
                            title = spec.title,
                            onClick = spec.onClick,
                            highlighted = spec.highlighted,
                            testTag = spec.testTag,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SettingsHubTile(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    highlighted: Boolean = false,
) {
    val shape = RoundedCornerShape(16.dp)
    val bg = if (highlighted) {
        MohamedLoversPalette.GoldGlow.copy(alpha = 0.12f)
    } else {
        Color.White.copy(alpha = 0.04f)
    }
    val borderColor = if (highlighted) {
        MohamedLoversPalette.GoldBase.copy(alpha = 0.55f)
    } else {
        Color.White.copy(alpha = 0.08f)
    }
    Box(
        modifier = modifier
            .height(80.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(MohamedLoversPalette.GoldGlow.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MohamedLoversPalette.GoldGlow,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun SettingsAppOpensStrip(
    views: Long,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, MohamedLoversPalette.GoldBase.copy(alpha = 0.35f), shape)
            .testTag("settings_app_opens_strip")
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(MohamedLoversPalette.GoldGlow.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Smartphone,
                contentDescription = null,
                tint = MohamedLoversPalette.GoldHighlight,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = stringResource(Res.string.settings_app_opens_count),
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = formatLongArabicIndicGrouped(views),
            color = MohamedLoversPalette.GoldHighlight,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
internal fun SettingLinkRow(
    label: String,
    onClick: () -> Unit,
    labelColor: Color = Color.White,
    subtitle: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    testTag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = labelColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.5f),
        )
    }
}

@Composable
internal fun SettingToggleRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    testTag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp,
            )
        }
        Spacer(modifier = Modifier.padding(8.dp))
        SettingsGreenSwitch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
internal fun SettingsGreenSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = MohamedLoversPalette.GoldGlow,
            checkedTrackColor = MohamedLoversPalette.ForestCore,
            checkedBorderColor = MohamedLoversPalette.ForestCore,
            uncheckedThumbColor = Color.White.copy(alpha = 0.85f),
            uncheckedTrackColor = Color.White.copy(alpha = 0.18f),
            uncheckedBorderColor = Color.White.copy(alpha = 0.25f),
        ),
    )
}

@Composable
internal fun SupporterStatusCard(tier: SupportTier, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1A1A2E))
            .border(1.dp, MohamedLoversPalette.GoldGlow.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = tier.emoji, fontSize = 24.sp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.settings_supporter_status, tier.label),
                color = MohamedLoversPalette.GoldGlow,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
            Text(
                text = stringResource(Res.string.settings_manage_features),
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp,
            )
        }
        Text(
            text = "✅",
            fontSize = 18.sp,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun LanguageChipRow(
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
) {
    val languages = listOf(
        "ar" to stringResource(Res.string.settings_language_ar),
        "en" to stringResource(Res.string.settings_language_en),
        "ur" to stringResource(Res.string.settings_language_ur),
        "zh" to stringResource(Res.string.settings_language_zh),
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    ) {
        languages.forEach { (tag, label) ->
            FilterChip(
                selected = selectedLanguage == tag,
                onClick = { onLanguageSelected(tag) },
                label = { Text(label, fontSize = 14.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MohamedLoversPalette.GoldGlow.copy(alpha = 0.2f),
                    selectedLabelColor = MohamedLoversPalette.GoldGlow,
                    labelColor = Color.White.copy(alpha = 0.7f),
                ),
                border = FilterChipDefaults.filterChipBorder(
                    borderColor = Color.White.copy(alpha = 0.2f),
                    selectedBorderColor = MohamedLoversPalette.GoldGlow.copy(alpha = 0.5f),
                    enabled = true,
                    selected = selectedLanguage == tag,
                ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun MushafSettingsSection(
    style: MushafStyle,
    onStyle: (MushafStyle) -> Unit,
    darkPaper: Boolean,
    onDarkPaper: (Boolean) -> Unit,
    pageCurl: Boolean,
    onPageCurl: (Boolean) -> Unit,
    twoPageSpread: Boolean,
    onTwoPageSpread: (Boolean) -> Unit,
    divisionMarks: Boolean,
    onDivisionMarks: (Boolean) -> Unit,
    showPageLettersAfterCredit: Boolean,
    onShowPageLettersAfterCredit: (Boolean) -> Unit,
    textSize: MushafTextSize,
    onTextSize: (MushafTextSize) -> Unit,
    lineSpacing: MushafLineSpacing,
    onLineSpacing: (MushafLineSpacing) -> Unit,
    pageNumberSize: MushafPageNumberSize,
    onPageNumberSize: (MushafPageNumberSize) -> Unit,
    frameSpacing: MushafFrameSpacing,
    onFrameSpacing: (MushafFrameSpacing) -> Unit,
) {
    Text(
        text = stringResource(Res.string.settings_mushaf_style),
        color = Color.White.copy(alpha = 0.7f),
        fontSize = 13.sp,
    )
    SettingsChoiceChips(
        options = MushafStyle.entries,
        selected = style,
        label = { mushafStyleLabel(it) },
        onSelected = onStyle,
    )
    SettingToggleRow(
        label = stringResource(Res.string.settings_mushaf_dark),
        subtitle = stringResource(Res.string.settings_mushaf_dark_subtitle),
        checked = darkPaper,
        onToggle = onDarkPaper,
    )
    SettingToggleRow(
        label = stringResource(Res.string.settings_mushaf_curl),
        subtitle = stringResource(Res.string.settings_mushaf_curl_subtitle),
        checked = pageCurl,
        onToggle = onPageCurl,
    )
    SettingToggleRow(
        label = stringResource(Res.string.settings_mushaf_spread),
        subtitle = stringResource(Res.string.settings_mushaf_spread_subtitle),
        checked = twoPageSpread,
        onToggle = onTwoPageSpread,
    )
    SettingToggleRow(
        label = stringResource(Res.string.settings_mushaf_marks),
        subtitle = stringResource(Res.string.settings_mushaf_marks_subtitle),
        checked = divisionMarks,
        onToggle = onDivisionMarks,
    )
    SettingToggleRow(
        label = stringResource(Res.string.settings_mushaf_page_letters),
        subtitle = stringResource(Res.string.settings_mushaf_page_letters_subtitle),
        checked = showPageLettersAfterCredit,
        onToggle = onShowPageLettersAfterCredit,
        testTag = "settings_mushaf_page_letters",
    )
    Text(
        text = stringResource(Res.string.settings_mushaf_text_size),
        color = Color.White.copy(alpha = 0.7f),
        fontSize = 13.sp,
        modifier = Modifier.padding(top = 8.dp),
    )
    Text(
        text = stringResource(Res.string.settings_mushaf_text_size_subtitle),
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 12.sp,
    )
    SettingsChoiceChips(
        options = MushafTextSize.entries,
        selected = textSize,
        label = { mushafTextSizeLabel(it) },
        onSelected = onTextSize,
        testTag = "settings_mushaf_text_size",
    )
    Text(
        text = stringResource(Res.string.settings_mushaf_line_spacing),
        color = Color.White.copy(alpha = 0.7f),
        fontSize = 13.sp,
        modifier = Modifier.padding(top = 8.dp),
    )
    Text(
        text = stringResource(Res.string.settings_mushaf_line_spacing_subtitle),
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 12.sp,
    )
    SettingsChoiceChips(
        options = MushafLineSpacing.entries,
        selected = lineSpacing,
        label = { mushafLineSpacingLabel(it) },
        onSelected = onLineSpacing,
        testTag = "settings_mushaf_line_spacing",
    )
    Text(
        text = stringResource(Res.string.settings_mushaf_page_number),
        color = Color.White.copy(alpha = 0.7f),
        fontSize = 13.sp,
        modifier = Modifier.padding(top = 8.dp),
    )
    Text(
        text = stringResource(Res.string.settings_mushaf_page_number_subtitle),
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 12.sp,
    )
    SettingsChoiceChips(
        options = MushafPageNumberSize.entries,
        selected = pageNumberSize,
        label = { mushafPageNumberLabel(it) },
        onSelected = onPageNumberSize,
    )
    Text(
        text = stringResource(Res.string.settings_mushaf_frame_spacing),
        color = Color.White.copy(alpha = 0.7f),
        fontSize = 13.sp,
        modifier = Modifier.padding(top = 4.dp),
    )
    Text(
        text = stringResource(Res.string.settings_mushaf_frame_spacing_subtitle),
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 12.sp,
    )
    SettingsChoiceChips(
        options = MushafFrameSpacing.entries,
        selected = frameSpacing,
        label = { mushafFrameSpacingLabel(it) },
        onSelected = onFrameSpacing,
    )
}

@Composable
private fun mushafStyleLabel(style: MushafStyle): String = when (style) {
    MushafStyle.Classic -> stringResource(Res.string.settings_mushaf_style_classic)
    MushafStyle.Modern -> stringResource(Res.string.settings_mushaf_style_modern)
    MushafStyle.Madinah -> stringResource(Res.string.settings_mushaf_style_madinah)
    MushafStyle.Cairo -> stringResource(Res.string.settings_mushaf_style_cairo)
    MushafStyle.Diyanet -> stringResource(Res.string.settings_mushaf_style_diyanet)
    MushafStyle.IndoPak -> stringResource(Res.string.settings_mushaf_style_indopak)
}

@Composable
private fun mushafLineSpacingLabel(spacing: MushafLineSpacing): String = when (spacing) {
    MushafLineSpacing.Compact -> stringResource(Res.string.settings_mushaf_line_spacing_compact)
    MushafLineSpacing.Normal -> stringResource(Res.string.settings_mushaf_line_spacing_normal)
}

@Composable
private fun mushafTextSizeLabel(size: MushafTextSize): String = when (size) {
    MushafTextSize.Small -> stringResource(Res.string.settings_mushaf_text_size_small)
    MushafTextSize.Default -> stringResource(Res.string.settings_mushaf_text_size_default)
    MushafTextSize.Large -> stringResource(Res.string.settings_mushaf_text_size_large)
    MushafTextSize.Larger -> stringResource(Res.string.settings_mushaf_text_size_larger)
}

@Composable
private fun mushafPageNumberLabel(size: MushafPageNumberSize): String = when (size) {
    MushafPageNumberSize.Compact -> stringResource(Res.string.settings_mushaf_page_number_compact)
    MushafPageNumberSize.Default -> stringResource(Res.string.settings_mushaf_page_number_default)
    MushafPageNumberSize.Large -> stringResource(Res.string.settings_mushaf_page_number_large)
}

@Composable
private fun mushafFrameSpacingLabel(spacing: MushafFrameSpacing): String = when (spacing) {
    MushafFrameSpacing.Default -> stringResource(Res.string.settings_mushaf_frame_spacing_default)
    MushafFrameSpacing.Wide -> stringResource(Res.string.settings_mushaf_frame_spacing_wide)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun <T> SettingsChoiceChips(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelected: (T) -> Unit,
    testTag: String? = null,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 8.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelected(option) },
                label = { Text(label(option), fontSize = 14.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MohamedLoversPalette.GoldGlow.copy(alpha = 0.2f),
                    selectedLabelColor = MohamedLoversPalette.GoldGlow,
                    labelColor = Color.White.copy(alpha = 0.7f),
                ),
                border = FilterChipDefaults.filterChipBorder(
                    borderColor = Color.White.copy(alpha = 0.2f),
                    selectedBorderColor = MohamedLoversPalette.GoldGlow.copy(alpha = 0.5f),
                    enabled = true,
                    selected = isSelected,
                ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SalawatVariantButton(
    selectedIndex: Int,
    onClick: () -> Unit,
) {
    val safeSelectedIndex = selectedIndex.coerceIn(0, SalawatVariants.COUNT - 1)
    val selectedText = stringResource(SalawatVariants.textResIds[safeSelectedIndex])

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.settings_salawat_variant_header),
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.7f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = selectedText,
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MohamedLoversPalette.GoldGlow.copy(alpha = 0.8f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SalawatVariantSelectorSheet(
    selectedIndex: Int,
    onDismiss: () -> Unit,
    onSelected: (Int) -> Unit,
) {
    val safeSelectedIndex = selectedIndex.coerceIn(0, SalawatVariants.COUNT - 1)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF16213e),
        contentColor = Color.White,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(Res.string.settings_salawat_variant_header),
                color = MohamedLoversPalette.GoldGlow,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp),
            )

            SalawatVariants.textResIds.forEachIndexed { index, resId ->
                val selected = index == safeSelectedIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) MohamedLoversPalette.GoldGlow.copy(alpha = 0.12f)
                            else Color.White.copy(alpha = 0.04f),
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) MohamedLoversPalette.GoldGlow.copy(alpha = 0.5f)
                            else Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .clickable { onSelected(index) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { onSelected(index) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = MohamedLoversPalette.GoldGlow,
                            unselectedColor = Color.White.copy(alpha = 0.5f),
                        ),
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = stringResource(resId),
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.75f),
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
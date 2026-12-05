package tools.mo3ta.salo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.*
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppGuideScreen(onBack: () -> Unit) {
    Scaffold(
        modifier = Modifier.testTag("app_guide_screen"),
        containerColor = Color(0xFF0f0f1a),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.settings_app_guide),
                        color = MohamedLoversPalette.GoldGlow,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.mohamed_lovers_back_cd),
                            tint = MohamedLoversPalette.GoldGlow,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF16213e)),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            appGuideSections().forEach { section ->
                GuideSectionBlock(section)
            }
        }
    }
}

@Composable
private fun GuideSectionBlock(section: GuideSection) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(section.titleRes),
            color = MohamedLoversPalette.GoldWarm,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 2.dp),
        )
        section.entries.forEach { entry ->
            GuideEntryCard(entry)
        }
    }
}

@Composable
private fun GuideEntryCard(entry: GuideEntry) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF16213e).copy(alpha = 0.85f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = entry.icon,
                contentDescription = null,
                tint = MohamedLoversPalette.GoldHighlight,
                modifier = Modifier.size(26.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(entry.titleRes),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                )
                Text(
                    text = stringResource(entry.bodyRes),
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
            }
        }
    }
}

private data class GuideSection(
    val titleRes: StringResource,
    val entries: List<GuideEntry>,
)

private data class GuideEntry(
    val icon: ImageVector,
    val titleRes: StringResource,
    val bodyRes: StringResource,
)

@Composable
private fun appGuideSections(): List<GuideSection> = listOf(
    GuideSection(
        titleRes = Res.string.guide_section_home,
        entries = listOf(
            GuideEntry(Icons.Filled.Favorite, Res.string.guide_home_counter_title, Res.string.guide_home_counter_body),
            GuideEntry(Icons.Filled.EmojiEvents, Res.string.guide_home_leaderboard_title, Res.string.guide_home_leaderboard_body),
            GuideEntry(Icons.Filled.Groups, Res.string.guide_home_community_title, Res.string.guide_home_community_body),
            GuideEntry(Icons.Filled.Star, Res.string.guide_home_daily_badge_title, Res.string.guide_home_daily_badge_body),
        ),
    ),
    GuideSection(
        titleRes = Res.string.guide_section_challenges,
        entries = listOf(
            GuideEntry(Icons.Filled.AutoAwesome, Res.string.guide_challenges_daily_title, Res.string.guide_challenges_daily_body),
            GuideEntry(Icons.Filled.Book, Res.string.guide_challenges_khatma_title, Res.string.guide_challenges_khatma_body),
            GuideEntry(Icons.Filled.Groups, Res.string.guide_challenges_ahl_title, Res.string.guide_challenges_ahl_body),
            GuideEntry(Icons.Filled.Event, Res.string.guide_challenges_seasonal_title, Res.string.guide_challenges_seasonal_body),
            GuideEntry(Icons.Filled.VolunteerActivism, Res.string.guide_challenges_goal_title, Res.string.guide_challenges_goal_body),
        ),
    ),
    GuideSection(
        titleRes = Res.string.guide_section_achievements,
        entries = listOf(
            GuideEntry(Icons.Filled.EmojiEvents, Res.string.guide_achievements_ranks_title, Res.string.guide_achievements_ranks_body),
            GuideEntry(Icons.Filled.AutoAwesome, Res.string.guide_achievements_streak_title, Res.string.guide_achievements_streak_body),
            GuideEntry(Icons.Filled.Star, Res.string.guide_achievements_challenges_title, Res.string.guide_achievements_challenges_body),
            GuideEntry(Icons.Filled.VolunteerActivism, Res.string.guide_achievements_medals_title, Res.string.guide_achievements_medals_body),
        ),
    ),
    GuideSection(
        titleRes = Res.string.guide_section_ramadan,
        entries = listOf(
            GuideEntry(Icons.Filled.MenuBook, Res.string.guide_ramadan_prep_title, Res.string.guide_ramadan_prep_body),
            GuideEntry(Icons.Filled.NightsStay, Res.string.guide_ramadan_diary_title, Res.string.guide_ramadan_diary_body),
            GuideEntry(Icons.Filled.Event, Res.string.guide_ramadan_prayer_title, Res.string.guide_ramadan_prayer_body),
            GuideEntry(Icons.Filled.Notifications, Res.string.guide_ramadan_reminders_title, Res.string.guide_ramadan_reminders_body),
            GuideEntry(Icons.Filled.AutoStories, Res.string.guide_ramadan_extras_title, Res.string.guide_ramadan_extras_body),
            GuideEntry(Icons.Filled.Groups, Res.string.guide_ramadan_community_title, Res.string.guide_ramadan_community_body),
        ),
    ),
    GuideSection(
        titleRes = Res.string.guide_section_content,
        entries = listOf(
            GuideEntry(Icons.Filled.AutoStories, Res.string.guide_content_hadith_title, Res.string.guide_content_hadith_body),
            GuideEntry(Icons.Filled.Groups, Res.string.guide_content_experiences_title, Res.string.guide_content_experiences_body),
        ),
    ),
    GuideSection(
        titleRes = Res.string.guide_section_settings,
        entries = listOf(
            GuideEntry(Icons.Filled.Settings, Res.string.guide_settings_hub_title, Res.string.guide_settings_hub_body),
            GuideEntry(Icons.Filled.Person, Res.string.guide_settings_account_title, Res.string.guide_settings_account_body),
            GuideEntry(Icons.Filled.MenuBook, Res.string.guide_settings_mushaf_title, Res.string.guide_settings_mushaf_body),
            GuideEntry(Icons.Filled.VolunteerActivism, Res.string.guide_settings_featured_title, Res.string.guide_settings_featured_body),
            GuideEntry(Icons.Filled.Groups, Res.string.guide_settings_referral_title, Res.string.guide_settings_referral_body),
        ),
    ),
)
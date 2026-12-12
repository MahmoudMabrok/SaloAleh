package tools.mo3ta.salo.ui.quran

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Gear / entry on the Quran challenge screen; opens mushaf display settings (Android). */
@Composable
expect fun MushafChallengeSettingsIcon(modifier: Modifier = Modifier)

/** Text row on the Quran challenge scroll area; same settings as [MushafChallengeSettingsIcon]. */
@Composable
expect fun MushafChallengeSettingsRow(modifier: Modifier = Modifier)
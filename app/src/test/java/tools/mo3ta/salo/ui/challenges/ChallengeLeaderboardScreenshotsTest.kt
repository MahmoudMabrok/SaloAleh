package tools.mo3ta.salo.ui.challenges

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.ui.albaqara.AlBaqaraColors
import tools.mo3ta.salo.ui.albaqara.AlBaqaraLeaderboardPanel
import tools.mo3ta.salo.domain.AlBaqaraLeaderboardEntry
import tools.mo3ta.salo.domain.DhikrLeaderboardEntry
import tools.mo3ta.salo.ui.alfhasana.AlfHasanaColors
import tools.mo3ta.salo.ui.components.ChallengeLeaderboardRow
import tools.mo3ta.salo.ui.components.ChallengeLeaderboardRowColors
import tools.mo3ta.salo.ui.dhikr.DhikrColors
import tools.mo3ta.salo.ui.dhikr.DhikrLeaderboardPanel
import tools.mo3ta.salo.ui.ghars.GharsColors
import tools.mo3ta.salo.ui.hawqala.HawqalaColors
import tools.mo3ta.salo.ui.istighfar.IstighfarColors
import tools.mo3ta.salo.ui.kalimat.KalimatColors
import tools.mo3ta.salo.ui.quran.QuranColors
import tools.mo3ta.salo.ui.zabad.ZabadColors

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w360dp-h640dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class ChallengeLeaderboardScreenshotsTest {

    /** Long enough to wrap to two lines beside the ⭐ داعم pill at 360dp. */
    private val longName = "اللهم بارك لنا في رجب وشعبان وشهر رمضان المبارك"
    private val supporterLabel = "⭐ داعم"

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!)
        return if (File(dir, "settings.gradle.kts").exists()) dir else checkNotNull(dir.parentFile)
    }

    private fun shotDir(phase: String): File =
        File(repoRoot(), "build/challenge-leaderboard-screenshots/$phase").apply { mkdirs() }

    private fun save(activity: ComponentActivity, phase: String, challengeId: String) {
        val view = activity.window.decorView
        assertTrue(view.width > 0)
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = File(shotDir(phase), "$challengeId.png")
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue("screenshot too small: ${out.absolutePath}", out.length() > 6_000)
    }

    private fun runShot(
        background: androidx.compose.ui.graphics.Color,
        heightDp: Int = 248,
        phase: String,
        challengeId: String,
        content: @androidx.compose.runtime.Composable () -> Unit,
    ) = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        Modifier
                            .width(360.dp)
                            .height(heightDp.dp)
                            .background(background)
                            .padding(8.dp),
                    ) {
                        content()
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText(longName, substring = true).assertIsDisplayed()
        if (!(phase == "before" && challengeId == "albaqara")) {
            onNodeWithText(supporterLabel, substring = true).assertIsDisplayed()
        }
        save(activity!!, phase, challengeId)
    }

    private fun supporterEntry(uid: String, rank: Int) = DhikrLeaderboardEntry(
        uid = uid,
        countryCode = "EG",
        count = 1,
        rank = rank,
        rankChange = "same",
        nickname = longName,
        isSupporter = true,
        goldMedals = 4,
        silverMedals = 2,
        bronzeMedals = 1,
    )

    private fun peerEntry(uid: String, rank: Int) = DhikrLeaderboardEntry(
        uid = uid,
        countryCode = "SA",
        count = 1,
        rank = rank,
        rankChange = "same",
        nickname = "مشارك",
    )

    @Test fun dhikr_before() = dhikrShot("before", legacy = true)
    @Test fun dhikr_after() = dhikrShot("after", legacy = false)

    private fun dhikrShot(phase: String, legacy: Boolean) {
        runShot(DhikrColors.Cream, phase = phase, challengeId = "dhikr") {
            if (legacy) {
                LegacyChallengeLeaderboardRow(
                    rank = 1,
                    rankChange = "same",
                    countryCode = "EG",
                    nickname = longName,
                    isSupporter = true,
                    isCurrentUser = false,
                    count = 1,
                    countUnit = "مرة",
                    colors = dhikrColors(),
                    inlineMedals = false,
                    goldMedals = 4,
                    silverMedals = 2,
                    bronzeMedals = 1,
                )
                LegacyChallengeLeaderboardRow(
                    rank = 2,
                    rankChange = "same",
                    countryCode = "SA",
                    nickname = "مشارك",
                    isSupporter = false,
                    isCurrentUser = false,
                    count = 1,
                    countUnit = "مرة",
                    colors = dhikrColors(),
                    inlineMedals = false,
                )
            } else {
                DhikrLeaderboardPanel(
                    entries = listOf(supporterEntry("1", 1), peerEntry("2", 2)),
                    currentUid = "none",
                    participantCount = 12,
                    isLoading = false,
                )
            }
        }
    }

    @Test fun albaqara_before() = albaqaraShot("before", legacy = true)
    @Test fun albaqara_after() = albaqaraShot("after", legacy = false)

    private fun albaqaraShot(phase: String, legacy: Boolean) {
        runShot(AlBaqaraColors.Cream, heightDp = 280, phase = phase, challengeId = "albaqara") {
            if (legacy) {
                LegacyChallengeLeaderboardRow(
                    rank = 1,
                    rankChange = "same",
                    countryCode = "EG",
                    nickname = longName,
                    isSupporter = true,
                    isCurrentUser = false,
                    count = 1,
                    countUnit = "مرة",
                    colors = albaqaraColors(),
                    inlineMedals = true,
                    goldMedals = 4,
                    silverMedals = 2,
                    bronzeMedals = 1,
                )
                LegacyChallengeLeaderboardRow(
                    rank = 2,
                    rankChange = "same",
                    countryCode = "SA",
                    nickname = "مشارك",
                    isSupporter = false,
                    isCurrentUser = false,
                    count = 1,
                    countUnit = "مرة",
                    colors = albaqaraColors(),
                    inlineMedals = true,
                )
            } else {
                AlBaqaraLeaderboardPanel(
                    entries = listOf(
                        AlBaqaraLeaderboardEntry(
                            uid = "1",
                            countryCode = "EG",
                            count = 1,
                            rank = 1,
                            rankChange = "same",
                            nickname = longName,
                            isSupporter = true,
                            goldMedals = 4,
                            silverMedals = 2,
                            bronzeMedals = 1,
                        ),
                        AlBaqaraLeaderboardEntry(
                            uid = "2",
                            countryCode = "SA",
                            count = 1,
                            rank = 2,
                            rankChange = "same",
                            nickname = "مشارك",
                        ),
                    ),
                    currentUid = "none",
                    participantCount = 8,
                    isLoading = false,
                )
            }
        }
    }

    private fun fixedRowShot(
        phase: String,
        challengeId: String,
        background: androidx.compose.ui.graphics.Color,
        colors: ChallengeLeaderboardRowColors,
        countUnit: String,
        legacy: Boolean,
    ) {
        runShot(background, phase = phase, challengeId = challengeId) {
            val rows: @androidx.compose.runtime.Composable () -> Unit = {
                if (legacy) {
                    LegacyChallengeLeaderboardRow(
                        1, "same", "EG", longName, true, false, 1, countUnit, colors,
                        inlineMedals = challengeId == "albaqara",
                        goldMedals = 4, silverMedals = 2, bronzeMedals = 1,
                    )
                    LegacyChallengeLeaderboardRow(
                        2, "same", "SA", "مشارك", false, false, 1, countUnit, colors,
                        inlineMedals = challengeId == "albaqara",
                    )
                } else {
                    ChallengeLeaderboardRow(
                        rank = 1,
                        rankChange = "same",
                        countryCode = "EG",
                        nickname = longName,
                        isSupporter = true,
                        isCurrentUser = false,
                        count = 1,
                        countUnit = countUnit,
                        newRankLabel = "جديد",
                        colors = colors,
                        goldMedals = 4,
                        silverMedals = 2,
                        bronzeMedals = 1,
                    )
                    ChallengeLeaderboardRow(
                        rank = 2,
                        rankChange = "same",
                        countryCode = "SA",
                        nickname = "مشارك",
                        isSupporter = false,
                        isCurrentUser = false,
                        count = 1,
                        countUnit = countUnit,
                        newRankLabel = "جديد",
                        colors = colors,
                    )
                }
            }
            rows()
        }
    }

    @Test fun quran_before() = fixedRowShot("before", "quran", QuranColors.Cream, quranColors(), "صفحة", true)
    @Test fun quran_after() = fixedRowShot("after", "quran", QuranColors.Cream, quranColors(), "صفحة", false)

    @Test fun zabad_before() = fixedRowShot("before", "zabad", ZabadColors.Cream, zabadColors(), "مرة", true)
    @Test fun zabad_after() = fixedRowShot("after", "zabad", ZabadColors.Cream, zabadColors(), "مرة", false)

    @Test fun istighfar_before() = fixedRowShot("before", "istighfar", IstighfarColors.Cream, istighfarColors(), "مرة", true)
    @Test fun istighfar_after() = fixedRowShot("after", "istighfar", IstighfarColors.Cream, istighfarColors(), "مرة", false)

    @Test fun hawqala_before() = fixedRowShot("before", "hawqala", HawqalaColors.Cream, hawqalaColors(), "مرة", true)
    @Test fun hawqala_after() = fixedRowShot("after", "hawqala", HawqalaColors.Cream, hawqalaColors(), "مرة", false)

    @Test fun kalimat_before() = fixedRowShot("before", "kalimat", KalimatColors.Cream, kalimatColors(), "مرة", true)
    @Test fun kalimat_after() = fixedRowShot("after", "kalimat", KalimatColors.Cream, kalimatColors(), "مرة", false)

    @Test fun alfhasana_before() = fixedRowShot("before", "alfhasana", AlfHasanaColors.Cream, alfhasanaColors(), "مرة", true)
    @Test fun alfhasana_after() = fixedRowShot("after", "alfhasana", AlfHasanaColors.Cream, alfhasanaColors(), "مرة", false)

    @Test fun ghars_before() = fixedRowShot("before", "ghars", GharsColors.SandPale, gharsColors(), "نخلة", true)
    @Test fun ghars_after() = fixedRowShot("after", "ghars", GharsColors.SandPale, gharsColors(), "نخلة", false)

    @Test fun baqiyat_before() = fixedRowShot("before", "baqiyat", DhikrColors.Cream, dhikrColors(), "مرة", true)
    @Test fun baqiyat_after() = fixedRowShot("after", "baqiyat", DhikrColors.Cream, dhikrColors(), "مرة", false)
}

private fun dhikrColors() = ChallengeLeaderboardRowColors(
    ink = DhikrColors.Ink,
    muted = DhikrColors.Muted,
    accent = DhikrColors.Green,
    lightAccent = DhikrColors.LightGreen,
    avatarTrack = DhikrColors.Track,
)

private fun albaqaraColors() = ChallengeLeaderboardRowColors(
    ink = AlBaqaraColors.Ink,
    muted = AlBaqaraColors.Muted,
    accent = AlBaqaraColors.Accent,
    lightAccent = AlBaqaraColors.LightAccent,
    avatarTrack = AlBaqaraColors.Track,
)

private fun quranColors() = ChallengeLeaderboardRowColors(
    ink = QuranColors.Ink,
    muted = QuranColors.Muted,
    accent = QuranColors.Teal,
    lightAccent = QuranColors.LightTeal,
    avatarTrack = QuranColors.Track,
)

private fun zabadColors() = ChallengeLeaderboardRowColors(
    ink = ZabadColors.Ink,
    muted = ZabadColors.Muted,
    accent = ZabadColors.Amber,
    lightAccent = ZabadColors.LightAmber,
    avatarTrack = ZabadColors.Track,
)

private fun istighfarColors() = ChallengeLeaderboardRowColors(
    ink = IstighfarColors.Ink,
    muted = IstighfarColors.Muted,
    accent = IstighfarColors.Amber,
    lightAccent = IstighfarColors.LightAmber,
    avatarTrack = IstighfarColors.Track,
)

private fun hawqalaColors() = ChallengeLeaderboardRowColors(
    ink = HawqalaColors.Ink,
    muted = HawqalaColors.Muted,
    accent = HawqalaColors.Accent,
    lightAccent = HawqalaColors.LightAccent,
    avatarTrack = HawqalaColors.Track,
)

private fun kalimatColors() = ChallengeLeaderboardRowColors(
    ink = KalimatColors.Ink,
    muted = KalimatColors.Muted,
    accent = KalimatColors.Gold,
    lightAccent = KalimatColors.LightGold,
    avatarTrack = KalimatColors.Track,
)

private fun alfhasanaColors() = ChallengeLeaderboardRowColors(
    ink = AlfHasanaColors.Ink,
    muted = AlfHasanaColors.Muted,
    accent = AlfHasanaColors.Gold,
    lightAccent = AlfHasanaColors.LightGold,
    avatarTrack = AlfHasanaColors.Track,
)

private fun gharsColors() = ChallengeLeaderboardRowColors(
    ink = GharsColors.SheetInk,
    muted = GharsColors.SheetMuted,
    accent = GharsColors.Accent,
    lightAccent = GharsColors.Accent,
    avatarTrack = GharsColors.SheetTrack,
)
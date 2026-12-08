package tools.mo3ta.salo.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onAllNodesWithText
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
import tools.mo3ta.salo.domain.AhlAdhikrChallenge
import tools.mo3ta.salo.domain.AhlAdhikrEntry
import tools.mo3ta.salo.domain.DhikrLeaderboardEntry
import tools.mo3ta.salo.domain.HeroChallenge
import tools.mo3ta.salo.domain.HeroChallengeType
import tools.mo3ta.salo.domain.HeroEntry
import tools.mo3ta.salo.domain.HeroesBoard
import tools.mo3ta.salo.presentation.MohamedLoversLeaderboardEntry
import tools.mo3ta.salo.ui.components.HeroesSheetPanel
import tools.mo3ta.salo.ui.components.LeaderboardCard
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.dhikr.DhikrColors
import tools.mo3ta.salo.ui.dhikr.DhikrLeaderboardPanel
import tools.mo3ta.salo.ui.dhikr.DhikrShapes

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class PremiumSupporterBannerScreenshotTest {

    private val supporterLabel = "⭐ داعم"
    private val ahlNavy = Color(0xFF09142B)

    private fun ComposeUiTest.assertSupporterBadgeShown(minCount: Int = 1) {
        val count = onAllNodesWithText(supporterLabel, substring = true).fetchSemanticsNodes().size
        assertTrue("expected >= $minCount supporter badge(s), got $count", count >= minCount)
    }

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun saveScreenshot(name: String, activity: ComponentActivity) {
        val view = activity.window.decorView
        assertTrue(view.width > 0)
        assertTrue(view.height > 0)
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = File(repoRoot(), "docs/screenshots/premium-banner/$name.png").apply {
            parentFile?.mkdirs()
        }
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(out.length() > 8_000)
    }

    private fun sampleDhikrLeaderboard(): List<DhikrLeaderboardEntry> = listOf(
        DhikrLeaderboardEntry(
            uid = "uid-1",
            countryCode = "EG",
            count = 213,
            rank = 1,
            rankChange = "same",
            nickname = "محمود",
            streak = 12,
            isSupporter = true,
        ),
        DhikrLeaderboardEntry(
            uid = "uid-2",
            countryCode = "SA",
            count = 198,
            rank = 2,
            rankChange = "down",
            nickname = "سارة",
            streak = 5,
        ),
        DhikrLeaderboardEntry(
            uid = "uid-3",
            countryCode = "JO",
            count = 176,
            rank = 3,
            rankChange = "up",
            nickname = "يوسف",
            streak = 3,
        ),
        DhikrLeaderboardEntry(
            uid = "uid-4",
            countryCode = "AE",
            count = 150,
            rank = 4,
            rankChange = "new",
            nickname = "نور",
        ),
        DhikrLeaderboardEntry(
            uid = "me",
            countryCode = "EG",
            count = 134,
            rank = 5,
            rankChange = "same",
            nickname = "أنا",
            streak = 1,
            isSupporter = true,
        ),
    )

    private fun sampleYesterdayHeroesBoard(): HeroesBoard = HeroesBoard(
        date = "٢٠٢٦-٠٧-٠٩",
        challenges = listOf(
            HeroChallenge(
                type = HeroChallengeType.Salawat,
                entries = listOf(
                    HeroEntry(1, "محمود", 4_820, "EG", isSupporter = true),
                    HeroEntry(2, "سارة", 3_905, "SA"),
                    HeroEntry(3, "يوسف", 3_210, "JO"),
                ),
            ),
            HeroChallenge(
                type = HeroChallengeType.Dhikr,
                entries = listOf(
                    HeroEntry(1, "نور", 186, "AE"),
                    HeroEntry(2, "خالد", 172, "EG"),
                ),
            ),
            HeroChallenge(
                type = HeroChallengeType.Baqiyat,
                entries = listOf(
                    HeroEntry(1, "ريم", 24, "KW"),
                ),
            ),
        ) + HeroChallengeType.entries.drop(3).map { HeroChallenge(it, emptyList()) },
    )

    private fun sampleAhlAdhikrEntries(): List<AhlAdhikrEntry> = listOf(
        AhlAdhikrEntry("2FD00B", "محمود", streak = 21, countryCode = "EG", isSupporter = true),
        AhlAdhikrEntry("7A1C92", "سارة", streak = 18, countryCode = "SA"),
        AhlAdhikrEntry("B4E881", "يوسف", streak = 15, countryCode = "JO"),
        AhlAdhikrEntry("19F3AA", "نور", streak = 14, countryCode = "AE"),
        AhlAdhikrEntry("C0D7E2", "خالد", streak = 12, countryCode = "EG"),
    )

    @Test
    fun salawatLeaderboard_showsSupporterBadge() = runAndroidComposeUiTest<ComponentActivity> {
        activity!!.window.decorView.setBackgroundColor(AndroidColor.TRANSPARENT)
        val supporter = MohamedLoversLeaderboardEntry(
            rank = 1,
            displayTag = "EG • داعم",
            totalCount = 12_345,
            isCurrentUser = false,
            uid = "supporter-1",
            isSupporter = true,
        )
        val peer = MohamedLoversLeaderboardEntry(
            rank = 2,
            displayTag = "SA • سارة",
            totalCount = 9_800,
            isCurrentUser = false,
            uid = "peer-1",
        )
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(520.dp)
                            .background(MohamedLoversPalette.SkyTop)
                            .padding(12.dp),
                    ) {
                        LeaderboardCard(
                            topPlayers = listOf(supporter, peer),
                            selfEntry = null,
                            selfInTop = false,
                            isDaily = false,
                            isSwitching = false,
                            onToggleLeaderboardType = {},
                        )
                    }
                }
            }
        }
        waitForIdle()
        assertSupporterBadgeShown()
        saveScreenshot("salawat-leaderboard", activity!!)
    }

    @Test
    fun dhikrChallengeLeaderboard_showsSupporterBadge() = runAndroidComposeUiTest<ComponentActivity> {
        activity!!.window.decorView.setBackgroundColor(AndroidColor.parseColor("#0B6135"))
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(640.dp)
                            .background(Brush.verticalGradient(listOf(Color(0xFF0B6135), Color(0xFF064B2A))))
                            .padding(top = 56.dp, start = 8.dp, end = 8.dp),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(DhikrShapes.Hero)
                                .background(DhikrColors.Cream),
                        ) {
                            DhikrLeaderboardPanel(
                                entries = sampleDhikrLeaderboard(),
                                currentUid = "me",
                                participantCount = 128,
                                isLoading = false,
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        assertSupporterBadgeShown(minCount = 2)
        onNodeWithText("محمود", substring = true).assertIsDisplayed()
        onNodeWithText("سارة", substring = true).assertIsDisplayed()
        saveScreenshot("dhikr-challenge-leaderboard", activity!!)
    }

    @Test
    fun dhikrLeaderboard_currentUserAndSupporter_rowHighlight() = runAndroidComposeUiTest<ComponentActivity> {
        activity!!.window.decorView.setBackgroundColor(AndroidColor.parseColor("#0B6135"))
        val entries = listOf(
            DhikrLeaderboardEntry(
                uid = "uid-1",
                countryCode = "EG",
                count = 213,
                rank = 1,
                rankChange = "same",
                nickname = "محمود",
                isSupporter = true,
            ),
            DhikrLeaderboardEntry(
                uid = "me",
                countryCode = "EG",
                count = 198,
                rank = 2,
                rankChange = "up",
                nickname = "أنا",
                streak = 4,
                isSupporter = true,
            ),
            DhikrLeaderboardEntry(
                uid = "uid-3",
                countryCode = "SA",
                count = 176,
                rank = 3,
                rankChange = "down",
                nickname = "سارة",
            ),
        )
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(420.dp)
                            .background(DhikrColors.Cream),
                    ) {
                        DhikrLeaderboardPanel(
                            entries = entries,
                            currentUid = "me",
                            participantCount = 64,
                            isLoading = false,
                        )
                    }
                }
            }
        }
        waitForIdle()
        assertSupporterBadgeShown(minCount = 2)
        onNodeWithText("أنا", substring = true).assertIsDisplayed()
        saveScreenshot("dhikr-leaderboard-me-supporter", activity!!)
    }

    @Test
    fun challengesScreen_leaderboardSheet_showsSupporterBadge() = runAndroidComposeUiTest<ComponentActivity> {
        activity!!.window.decorView.setBackgroundColor(AndroidColor.parseColor("#0B6135"))
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        Modifier
                            .width(411.dp)
                            .height(700.dp)
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0xFF0B6135), Color(0xFF064B2A))))
                            .padding(16.dp),
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                                .background(Color(0xFFFFFCF7)),
                        ) {
                            DhikrLeaderboardPanel(
                                entries = sampleDhikrLeaderboard(),
                                currentUid = "me",
                                participantCount = 128,
                                isLoading = false,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        assertSupporterBadgeShown(minCount = 2)
        saveScreenshot("challenges-leaderboard-sheet", activity!!)
    }

    @Test
    fun yesterdayHero_showsSupporterBadge() = runAndroidComposeUiTest<ComponentActivity> {
        activity!!.window.decorView.setBackgroundColor(AndroidColor.parseColor("#0D1B2A"))
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(720.dp)
                            .background(MohamedLoversPalette.SkyTop)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        HeroesSheetPanel(
                            board = sampleYesterdayHeroesBoard(),
                            isLoading = false,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
        waitForIdle()
        assertSupporterBadgeShown()
        onNodeWithText("بطل الأمس", substring = true).assertIsDisplayed()
        onNodeWithText("محمود", substring = true).assertIsDisplayed()
        saveScreenshot("yesterday-hero", activity!!)
    }

    @Test
    fun ahlAdhikrList_showsSupporterBadge() = runAndroidComposeUiTest<ComponentActivity> {
        activity!!.window.decorView.setBackgroundColor(AndroidColor.parseColor("#09142B"))
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(560.dp)
                            .background(ahlNavy)
                            .padding(horizontal = 12.dp, vertical = 16.dp),
                    ) {
                        ChallengeSection(
                            challenge = AhlAdhikrChallenge.DHIKR,
                            entries = sampleAhlAdhikrEntries(),
                        )
                    }
                }
            }
        }
        waitForIdle()
        assertSupporterBadgeShown()
        onNodeWithText("2FD00B، EG", substring = true).assertIsDisplayed()
        onNodeWithText("محمود", substring = true).assertIsDisplayed()
        saveScreenshot("ahl-adhikr-list", activity!!)
    }
}
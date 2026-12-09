package tools.mo3ta.salo.ui.league

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.league.LeagueSeedRepository
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class LeaguesPrototypeScreenshotTest {

    @Test
    fun leagueCard_coexistsWithGlobalLeaderboard() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1200.dp)
                        .background(MohamedLoversPalette.SkyTop),
                ) {
                    LeaguesInfoSheetCoexistencePanel()
                }
            }
        }
        waitForIdle()
        onNodeWithText("دوريك هذا الأسبوع", substring = true).assertIsDisplayed()
        onNodeWithText("المتصدرون", substring = true).assertIsDisplayed()
        snapshotPng(activity!!, "leagues_info_sheet_coexistence.png")
    }

    @Test
    fun leagueDetail_showsPromotionAndRelegationZones() = runAndroidComposeUiTest<ComponentActivity> {
        val standing = LeagueSeedRepository.sampleStanding()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MohamedLoversPalette.SkyTop),
                ) {
                    LeagueDetailScreen(standing = standing, onBack = {})
                }
            }
        }
        waitForIdle()
        onNodeWithText("تفاصيل الدوري", substring = true).assertIsDisplayed()
        onNodeWithText("يصعدون", substring = true).assertIsDisplayed()
        onNodeWithText("٤٬٨٢٠", substring = true).assertIsDisplayed()
        snapshotPng(activity!!, "leagues_detail_zones.png")
    }

    @Test
    fun leagueDetail_bottomShowsRelegationZone() = runAndroidComposeUiTest<ComponentActivity> {
        val standing = LeagueSeedRepository.sampleStanding()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MohamedLoversPalette.SkyTop),
                ) {
                    LeagueDetailScreen(
                        standing = standing,
                        onBack = {},
                        initialScroll = LeagueDetailInitialScroll.Bottom,
                    )
                }
            }
        }
        waitForIdle()
        mainClock.advanceTimeBy(500)
        waitForIdle()
        onNodeWithText("لاعب 30", substring = true).assertIsDisplayed()
        onNodeWithText("٦٧٠", substring = true).assertIsDisplayed()
        snapshotPng(activity!!, "leagues_detail_zones_bottom.png")
    }
}

private fun snapshotPng(activity: ComponentActivity, fileName: String) {
    runCatching {
        val view = activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        File("build/screenshots/$fileName")
            .apply { parentFile?.mkdirs() }
            .outputStream()
            .use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
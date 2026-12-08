package tools.mo3ta.salo.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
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
import tools.mo3ta.salo.domain.RankMovement
import tools.mo3ta.salo.ui.components.RankMovementBannerContent

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RankMovementBannerScreenshotTest {

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun capture(activity: ComponentActivity?, relativePath: String) {
        val decor = activity?.window?.decorView ?: return
        val bitmap = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).let { decor.draw(it) }
        val outFile = File(repoRoot(), relativePath)
        outFile.parentFile?.mkdirs()
        outFile.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun rankMovementBanner_roseTwoPositions() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface {
                        Box(Modifier.fillMaxSize().padding(16.dp)) {
                            RankMovementBannerContent(
                                movement = RankMovement.snapshot(oldRank = 17, newRank = 15),
                                visible = true,
                                onDismiss = {},
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithTag("rank_movement_banner").assertExists()
        capture(activity, "build/screenshots/rank-movement/rank-movement-rose.png")
    }

    @Test
    fun rankMovementBanner_droppedTwoPositions() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface {
                        Box(Modifier.fillMaxSize().padding(16.dp)) {
                            RankMovementBannerContent(
                                movement = RankMovement.snapshot(oldRank = 15, newRank = 17),
                                visible = true,
                                onDismiss = {},
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithTag("rank_movement_banner").assertExists()
        capture(activity, "build/screenshots/rank-movement/rank-movement-dropped.png")
    }
}
package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import java.io.File
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.dp
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tools.mo3ta.salo.TestApplication

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h220dp-xhdpi")
@OptIn(ExperimentalTestApi::class)
class QuranChallengeMushafSettingsScreenshotTest {

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!)
        return if (File(dir, "settings.gradle.kts").exists()) dir else checkNotNull(dir.parentFile)
    }

    private fun outDir(): File = File(repoRoot(), "docs/screenshots/quran-mushaf-ui").apply { mkdirs() }

    @Test
    fun challengeMushafSettingsRowVisible() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            KoinContext {
                Box(
                    Modifier
                        .width(411.dp)
                        .height(120.dp)
                        .background(QuranColors.Cream)
                        .padding(14.dp),
                ) {
                    MushafChallengeSettingsRow(modifier = Modifier.fillMaxWidth())
                }
            }
        }
        waitForIdle()
        val node = onNodeWithTag("quran_challenge_mushaf_settings_row")
        node.assertIsDisplayed()
        val bitmap = node.captureToImage().asAndroidBitmap()
        File(outDir(), "quran-challenge-mushaf-settings.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
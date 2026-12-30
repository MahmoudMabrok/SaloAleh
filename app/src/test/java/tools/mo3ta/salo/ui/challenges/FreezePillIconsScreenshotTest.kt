package tools.mo3ta.salo.ui.challenges

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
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
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

/**
 * Captures isolated freeze pills with 1, 2, and 3 remaining days for PR screenshots.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h260dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class FreezePillIconsScreenshotTest {

  @Test
  fun freezePill_oneTwoThreeSnowflakes() = runAndroidComposeUiTest<ComponentActivity> {
    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
          modifier = Modifier
            .width(320.dp)
            .background(MohamedLoversPalette.DeepBlue)
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          HubFreezeRemainingPill(freezeRemaining = 1, onClick = {})
          HubFreezeRemainingPill(freezeRemaining = 2, onClick = {})
          HubFreezeRemainingPill(freezeRemaining = 3, onClick = {})
        }
      }
    }
    waitForIdle()
    capture(activity, "freeze-pills-1-2-3")
  }

  private fun capture(act: ComponentActivity?, name: String) {
    val activity = act ?: return
    val view = activity.window.decorView
    if (view.width <= 0 || view.height <= 0) return
    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    view.draw(Canvas(bitmap))
    val out = File(repoRoot(), "docs/screenshots/challenges-freeze/$name.png")
    out.parentFile?.mkdirs()
    out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
  }

  private fun repoRoot(): File {
    var dir = File(System.getProperty("user.dir")!!)
    if (!File(dir, "app").isDirectory) dir = dir.parentFile!!
    return dir
  }
}
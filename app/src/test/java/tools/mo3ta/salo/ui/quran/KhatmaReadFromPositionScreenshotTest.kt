package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.presentation.KhatmaUi

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1200dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class KhatmaReadFromPositionScreenshotTest {

  private val sampleKhatma = KhatmaUi(
    number = 1,
    start = LocalDate(2026, 12, 1),
    days = 4,
    readCount = 120,
    remaining = 484,
    percent = 19,
    lastPage = 120,
    juz = 7,
    hizb = 13,
    surahName = "الأعراف",
    firstUnread = 1,
    isComplete = false,
    pages = (1..119).toSet(),
    readToday = setOf(118, 119, 120),
  )

  @Test
  fun khatmaCardAndReadPositionPicker_snapshots() = runAndroidComposeUiTest<ComponentActivity> {
    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
          Modifier
            .width(411.dp)
            .background(QuranColors.Cream)
            .padding(12.dp),
        ) {
          KhatmaHomeCard(
            khatma = sampleKhatma,
            mushafReady = true,
            onReadFromPosition = {},
            onContinueLast = {},
            onLog = {},
            onOpenMap = {},
            onOpenHistory = {},
            onStartNext = {},
          )
        }
      }
    }
    waitForIdle()
    onNodeWithText("اقرأ من موضع").assertIsDisplayed()
    runCatching {
      val view = activity!!.window.decorView
      val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
      view.draw(Canvas(bitmap))
      File("build/screenshots/khatma/read-from-position.png")
        .apply { parentFile?.mkdirs() }
        .outputStream()
        .use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

  }

  @Test
  fun readPositionPicker_pageMode_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
          Modifier
            .width(411.dp)
            .background(QuranColors.Cream)
            .padding(12.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            color = QuranColors.Cream,
            modifier = Modifier.fillMaxWidth(),
          ) {
            KhatmaReadFromPositionPanel(onDismiss = {}, onOpenPage = {})
          }
        }
      }
    }
    waitForIdle()
    onNodeWithText("رقم صفحة").assertIsDisplayed()
    onNodeWithText("افتح المصحف").assertIsDisplayed()
    runCatching {
      val view = activity!!.window.decorView
      val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
      view.draw(Canvas(bitmap))
      File("build/screenshots/khatma/read-from-position-picker.png")
        .apply { parentFile?.mkdirs() }
        .outputStream()
        .use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
  }
}
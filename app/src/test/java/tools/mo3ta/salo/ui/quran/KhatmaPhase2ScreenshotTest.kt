package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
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
import tools.mo3ta.salo.domain.KhatmaFinishForecast
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui
import tools.mo3ta.salo.presentation.KhatmaUi

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class KhatmaPhase2ScreenshotTest {

    private val today = LocalDate(2026, 12, 4)
    private val goal = LocalDate(2026, 12, 20)

    private val sampleKhatma = KhatmaUi(
        number = 1,
        start = LocalDate(2026, 11, 1),
        days = 34,
        readCount = 120,
        remaining = 484,
        percent = 19,
        lastPage = 120,
        juz = 7,
        hizb = 1,
        surahName = "الأعراف",
        firstUnread = 121,
        phase2 = KhatmaPhase2Ui(
            goalDate = goal,
            dailyWirdTarget = 32,
            newUniquePagesToday = 10,
            wirdProgress = 10f / 32f,
            wirdDone = false,
            forecast = KhatmaFinishForecast(
                averagePagesPerDay = 8.5,
                projectedFinishDate = LocalDate(2027, 1, 15),
                onTrack = false,
            ),
            reminderEnabled = true,
            reminderHour = 20,
            reminderMinute = 0,
        ),
    )

  @Test
  fun cardWithGoalAndForecast() = snapshot("phase2-card-goal-forecast") {
        KhatmaHomeCard(
            khatma = sampleKhatma,
            mushafReady = true,
            onContinueUnread = {},
            onContinueLast = {},
            onLog = {},
            onOpenMap = {},
            onOpenHistory = {},
            onStartNext = {},
            logVisible = false,
            modifier = Modifier.width(380.dp),
        )
    }

    @Test
    fun cardNoGoal() = snapshot("phase2-card-no-goal") {
        KhatmaHomeCard(
            khatma = sampleKhatma.copy(
                phase2 = KhatmaPhase2Ui(
                    forecast = KhatmaFinishForecast(
                        averagePagesPerDay = 6.0,
                        projectedFinishDate = LocalDate(2027, 2, 1),
                        onTrack = null,
                    ),
                ),
            ),
            mushafReady = true,
            onContinueUnread = {},
            onContinueLast = {},
            onLog = {},
            onOpenMap = {},
            onOpenHistory = {},
            onStartNext = {},
            logVisible = false,
            modifier = Modifier.width(380.dp),
        )
    }

    @Test
    fun goalSheet() = snapshot("phase2-goal-sheet") {
        KhatmaGoalSheet(
            visible = true,
            phase2 = sampleKhatma.phase2,
            today = today,
            onDismiss = {},
            onSave = { _, _, _, _ -> },
        )
    }

    private fun snapshot(name: String, content: @androidx.compose.runtime.Composable () -> Unit) =
        runAndroidComposeUiTest<ComponentActivity> {
            setContent {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    content()
                }
            }
            waitForIdle()
            runCatching {
                val view = activity!!.window.decorView
                val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                view.draw(Canvas(bitmap))
                val out = File("../../docs/screenshots/khatma/phase2/$name.png").apply { parentFile?.mkdirs() }
                out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
}
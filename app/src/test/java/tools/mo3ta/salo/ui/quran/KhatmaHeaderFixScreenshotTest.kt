package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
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
import tools.mo3ta.salo.presentation.KhatmaHistoryUi
import tools.mo3ta.salo.presentation.KhatmaUi

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class KhatmaHeaderFixScreenshotTest {

    private val mapKhatma = KhatmaUi(
        number = 1,
        start = LocalDate(2026, 12, 1),
        days = 4,
        readCount = 59,
        remaining = 545,
        percent = 10,
        lastPage = 59,
        firstUnread = 60,
        pages = (1..59).toSet(),
        readToday = setOf(57, 58, 59),
        history = listOf(
            KhatmaHistoryUi(
                number = 1,
                start = LocalDate(2026, 12, 1),
                end = null,
                days = 4,
                pageCount = 59,
                pagesPerDay = "14.8",
                inProgress = true,
            ),
        ),
        fastestDays = null,
        averageDaysLabel = null,
    )

    private val historyNoCompleted = mapKhatma

    private val historyWithCompleted = mapKhatma.copy(
        history = listOf(
            KhatmaHistoryUi(
                number = 2,
                start = LocalDate(2026, 10, 20),
                end = LocalDate(2026, 11, 2),
                days = 14,
                pageCount = 604,
                pagesPerDay = "43.1",
                inProgress = false,
            ),
            KhatmaHistoryUi(
                number = 1,
                start = LocalDate(2026, 12, 1),
                end = null,
                days = 4,
                pageCount = 59,
                pagesPerDay = "14.8",
                inProgress = true,
            ),
        ),
        fastestDays = 14,
        averageDaysLabel = "14",
        number = 2,
    )

    @Test
    fun pageMap_header() = capture("map", mapKhatma) { khatma ->
        KhatmaPageMap(khatma = khatma, mushafReady = true, onBack = {}, onOpenPage = {})
    }

    @Test
    fun history_zeroCompleted_header() = capture("history-zero-completed", historyNoCompleted) { khatma ->
        KhatmaHistoryScreen(khatma = khatma, onBack = {})
    }

    @Test
    fun history_withCompleted_header() = capture("history-with-completed", historyWithCompleted) { khatma ->
        KhatmaHistoryScreen(khatma = khatma, onBack = {})
    }

    @Test
    fun celebration_header() = capture("celebration", historyWithCompleted.copy(isComplete = true)) { khatma ->
        KhatmaCelebration(
            khatma = khatma,
            onStartNext = {},
            onOpenHistory = {},
            onDismiss = {},
        )
    }

    private fun capture(name: String, khatma: KhatmaUi, screen: @Composable (KhatmaUi) -> Unit) =
        runAndroidComposeUiTest<ComponentActivity> {
        val phase = System.getenv("KHATMA_SCREENSHOT_PHASE") ?: System.getProperty("khatma.screenshot.phase", "after")
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).height(900.dp)) {
                    screen(khatma)
                }
            }
        }
        waitForIdle()
        runCatching {
            onNodeWithText("ج 30", substring = true).performScrollTo()
        }
        waitForIdle()
        saveScreenshot(activity, phase, name)
    }
}

private fun saveScreenshot(activity: ComponentActivity?, phase: String, name: String) {
    runCatching {
        val view = activity!!.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val cwd = File(System.getProperty("user.dir"))
        val repoRoot = if (cwd.name == "app") cwd.parentFile!! else cwd
        val root = File(repoRoot, "docs/screenshots/khatma/header-fix/$phase")
        root.mkdirs()
        File(root, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
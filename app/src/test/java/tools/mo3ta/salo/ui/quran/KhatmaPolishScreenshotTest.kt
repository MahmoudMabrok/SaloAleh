package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import tools.mo3ta.salo.presentation.KhatmaHistoryUi
import tools.mo3ta.salo.presentation.KhatmaUi

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class KhatmaPolishScreenshotTest {

    private val richKhatma = KhatmaUi(
        number = 3,
        start = LocalDate(2026, 10, 20),
        days = 43,
        readCount = 234,
        remaining = 370,
        percent = 39,
        lastPage = 241,
        juz = 12,
        hizb = 24,
        surahName = "يوسف",
        firstUnread = 40,
        isComplete = false,
        pages = buildSet {
            addAll(50..241)
            addAll(293..304)
        },
        readToday = setOf(240, 241),
        history = listOf(
            KhatmaHistoryUi(
                number = 3,
                start = LocalDate(2026, 10, 20),
                end = null,
                days = 43,
                pageCount = 234,
                pagesPerDay = "5.4",
                inProgress = true,
            ),
            KhatmaHistoryUi(
                number = 2,
                start = LocalDate(2026, 9, 8),
                end = LocalDate(2026, 10, 19),
                days = 42,
                pageCount = 604,
                pagesPerDay = "14",
                inProgress = false,
            ),
            KhatmaHistoryUi(
                number = 1,
                start = LocalDate(2026, 7, 5),
                end = LocalDate(2026, 9, 7),
                days = 65,
                pageCount = 604,
                pagesPerDay = "9",
                inProgress = false,
            ),
        ),
        fastestDays = 42,
        averageDaysLabel = "54",
    )

    @Test
    fun mainCard_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = richKhatma,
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
        onNodeWithText("اقرأ من موضع", substring = true).assertIsDisplayed()
        saveScreenshot(activity, "main")
    }

    @Test
    fun logSheet_range_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        val readPages = richKhatma.pages
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .height(820.dp)
                        .background(QuranColors.Cream),
                ) {
                    Surface(
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = QuranColors.Cream,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ManualQuranSheetContent(
                            remaining = 50,
                            lastPage = 241,
                            readPages = readPages,
                            initialMode = ManualQuranLogMode.Range,
                            initialFrom = "236",
                            initialTo = "250",
                            witnessChecked = true,
                            onDismiss = {},
                            onSubmitPages = {},
                            onSubtract = {},
                        )
                    }
                }
            }
        }
        waitForIdle()
        saveScreenshot(activity, "log-range")
    }

    @Test
    fun pageMap_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).height(900.dp)) {
                    KhatmaPageMap(
                        khatma = richKhatma,
                        mushafReady = true,
                        onBack = {},
                        onOpenPage = {},
                    )
                }
            }
        }
        waitForIdle()
        saveScreenshot(activity, "page-map")
    }

    @Test
    fun celebration_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        val done = richKhatma.copy(isComplete = true)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).fillMaxSize()) {
                    KhatmaCelebration(
                        khatma = done,
                        onStartNext = {},
                        onOpenHistory = {},
                        onDismiss = {},
                    )
                }
            }
        }
        waitForIdle()
        saveScreenshot(activity, "celebration")
    }

    @Test
    fun history_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).height(950.dp)) {
                    KhatmaHistoryScreen(khatma = richKhatma, onBack = {})
                }
            }
        }
        waitForIdle()
        saveScreenshot(activity, "history")
    }
}

private fun saveScreenshot(activity: ComponentActivity?, name: String) {
    runCatching {
        val view = activity!!.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        File("build/screenshots/khatma/polish/$name.png")
            .apply { parentFile?.mkdirs() }
            .outputStream()
            .use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
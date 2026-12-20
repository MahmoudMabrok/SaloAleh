package tools.mo3ta.salo.ui.quran

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.presentation.KhatmaUi

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@OptIn(ExperimentalTestApi::class)
class KhatmaPageTilesNavigationTest {

    private val khatma = KhatmaUi(
        number = 1,
        start = LocalDate(2026, 12, 1),
        days = 20,
        readCount = 125,
        remaining = KHATMA_PAGE_COUNT - 125,
        percent = 20,
        lastPage = 107,
        juz = 6,
        hizb = 11,
        surahName = "المائدة",
        firstUnread = 103,
        pages = buildSet { addAll(1..102); add(107); addAll(108..125) },
    )

    private class Recorder {
        var lastPageTarget: Int? = null
        var firstUnreadTarget: Int? = null
    }

    @Test
    fun tappingLastPageTile_opensThatPage() = runAndroidComposeUiTest<ComponentActivity> {
        val recorder = Recorder()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = khatma,
                        mushafReady = true,
                        onReadFromPosition = {},
                        onContinueLast = {},
                        onLog = {},
                        onOpenMap = {},
                        onOpenHistory = {},
                        onStartNext = {},
                        onOpenLastPage = { recorder.lastPageTarget = it },
                        onOpenFirstUnread = { recorder.firstUnreadTarget = it },
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(KhatmaLastPageTileTag).performClick()
        assertEquals(107, recorder.lastPageTarget)
        assertNull(recorder.firstUnreadTarget)
    }

    @Test
    fun tappingFirstUnreadTile_opensThatPage() = runAndroidComposeUiTest<ComponentActivity> {
        val recorder = Recorder()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = khatma,
                        mushafReady = true,
                        onReadFromPosition = {},
                        onContinueLast = {},
                        onLog = {},
                        onOpenMap = {},
                        onOpenHistory = {},
                        onStartNext = {},
                        onOpenLastPage = { recorder.lastPageTarget = it },
                        onOpenFirstUnread = { recorder.firstUnreadTarget = it },
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(KhatmaFirstUnreadTileTag).performClick()
        assertEquals(103, recorder.firstUnreadTarget)
        assertNull(recorder.lastPageTarget)
    }

    @Test
    fun whenMushafNotReady_tilesAreNotClickable() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = khatma,
                        mushafReady = false,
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
        onNodeWithTag(KhatmaLastPageTileTag).assertDoesNotExist()
        onNodeWithTag(KhatmaFirstUnreadTileTag).assertDoesNotExist()
    }
}
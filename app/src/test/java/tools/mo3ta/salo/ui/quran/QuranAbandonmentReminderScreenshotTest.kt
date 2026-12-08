package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import java.io.File
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.getString
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.formatQuranAbandonmentNotificationBody
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.quran_abandonment_notif_nudge
import tools.mo3ta.salo.generated.resources.quran_abandonment_notif_title
import tools.mo3ta.salo.generated.resources.quran_abandonment_notif_verse
import tools.mo3ta.salo.notification.AndroidReminderNotifier
import tools.mo3ta.salo.notification.NotificationChannels
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui
import tools.mo3ta.salo.presentation.KhatmaUi

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class QuranAbandonmentReminderScreenshotTest {

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun captureView(view: android.view.View, name: String) {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).let { view.draw(it) }
        val outDir = File(repoRoot(), "docs/screenshots/quran-reminder").apply { mkdirs() }
        File(outDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun settingsToggleRenders() = runAndroidComposeUiTest<ComponentActivity> {
        val phase2 = KhatmaPhase2Ui(abandonmentReminderEnabled = true)
        val khatma = KhatmaUi(
            number = 1,
            readCount = 12,
            remaining = 592,
            percent = 2,
            todayNewForKhatma = 2,
            phase2 = phase2,
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaWirdEditSheetContent(
                        phase2 = phase2,
                        readCount = khatma.readCount,
                        newUniquePagesToday = khatma.todayNewForKhatma,
                        today = LocalDate(2026, 12, 8),
                        onSave = { _, _, _, _, _ -> },
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag("quran_abandonment_reminder_toggle").assertExists()
        onNodeWithText("تذكير بعدم هجر القرآن").assertExists()
        activity!!.window?.decorView?.let { captureView(it, "settings-toggle") }
    }

    @Test
    fun notificationPreviewRendersFullBody() = runAndroidComposeUiTest<ComponentActivity> {
        NotificationChannels.createAll(activity!!)
        val (title, body) = runBlocking {
            val title = getString(Res.string.quran_abandonment_notif_title)
            val body = formatQuranAbandonmentNotificationBody(
                getString(Res.string.quran_abandonment_notif_verse),
                getString(Res.string.quran_abandonment_notif_nudge),
            )
            title to body
        }
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(16.dp),
                ) {
                    Text(text = title, modifier = Modifier.fillMaxWidth())
                    Text(text = body, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        waitForIdle()
        activity!!.window?.decorView?.let { captureView(it, "notification-content") }
        AndroidReminderNotifier.postQuranAbandonment(activity!!)
        ShadowLooper.idleMainLooper()
        val notification = NotificationCompat.Builder(activity!!, NotificationChannels.CHANNEL_QURAN_ABANDONMENT)
            .setSmallIcon(tools.mo3ta.salo.R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .build()
        val rv = notification.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT)?.toString()
        check(rv?.contains("الفرقان") == true)
    }
}
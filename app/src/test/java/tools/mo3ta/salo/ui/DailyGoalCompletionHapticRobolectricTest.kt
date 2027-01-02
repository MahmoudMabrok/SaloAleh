package tools.mo3ta.salo.ui

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.test.assertContentEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowVibrator
import tools.mo3ta.salo.AndroidAppContext
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.DAILY_GOAL_HAPTIC_PULSE_MS

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class)
class DailyGoalCompletionHapticRobolectricTest {

    @After
    fun tearDown() {
        ShadowVibrator.reset()
    }

    @Test
    fun waveformTimings_onePulse_is120msOn() {
        assertContentEquals(longArrayOf(0L, DAILY_GOAL_HAPTIC_PULSE_MS), dailyGoalHapticWaveformTimings(1))
    }

    @Test
    fun waveformTimings_twoPulses_alternatesOnOff() {
        assertContentEquals(
            longArrayOf(0L, DAILY_GOAL_HAPTIC_PULSE_MS, DAILY_GOAL_HAPTIC_PULSE_MS, DAILY_GOAL_HAPTIC_PULSE_MS),
            dailyGoalHapticWaveformTimings(2),
        )
    }

    @Test
    fun waveformAmplitudes_zeroOnDelayAndPauseSegments() {
        assertContentEquals(
            intArrayOf(0, VibrationEffect.DEFAULT_AMPLITUDE),
            dailyGoalHapticWaveformAmplitudes(2),
        )
        assertContentEquals(
            intArrayOf(0, VibrationEffect.DEFAULT_AMPLITUDE, 0, VibrationEffect.DEFAULT_AMPLITUDE),
            dailyGoalHapticWaveformAmplitudes(4),
        )
    }

    @Test
    fun performDailyGoalCompletionHaptic_invokesVibratorWithWaveform() {
        AndroidAppContext.init(RuntimeEnvironment.getApplication())
        val context = RuntimeEnvironment.getApplication()
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        val shadow = shadowOf(vibrator) as ShadowVibrator

        performDailyGoalCompletionHaptic(2)

        assertTrue(shadow.isVibrating())
        assertContentEquals(dailyGoalHapticWaveformTimings(2), shadow.getPattern())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val attrs = requireNotNull(shadow.getVibrationAttributesFromLastVibration() as? VibrationAttributes)
            assertTrue(attrs.usage == VibrationAttributes.USAGE_NOTIFICATION)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val audio = requireNotNull(shadow.getAudioAttributesFromLastVibration())
            assertTrue(audio.usage == AudioAttributes.USAGE_NOTIFICATION)
        }
    }
}
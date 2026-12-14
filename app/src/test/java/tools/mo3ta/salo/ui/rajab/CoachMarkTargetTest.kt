package tools.mo3ta.salo.ui.rajab

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tools.mo3ta.salo.TestApplication

/**
 * Regression for 5.2.0 post-update crash: coach bounds were cleared during composition.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@OptIn(ExperimentalTestApi::class)
class CoachMarkTargetTest {

    @Test
    fun inactiveTarget_survivesParentRecomposition() {
        val generation = mutableStateOf(0)
        runAndroidComposeUiTest<ComponentActivity> {
            setContent { InactiveCoachTargetProbe(generation = generation.value) }
            onNodeWithText("0 null", substring = true).assertIsDisplayed()
            generation.value = 1
            waitForIdle()
            onNodeWithText("1 null", substring = true).assertIsDisplayed()
        }
    }
}

@Composable
private fun InactiveCoachTargetProbe(generation: Int) {
    val (handle, modifier) = rememberCoachMarkTarget(active = false)
    Text(
        text = "$generation ${handle.boundsInRoot}",
        modifier = modifier,
    )
}
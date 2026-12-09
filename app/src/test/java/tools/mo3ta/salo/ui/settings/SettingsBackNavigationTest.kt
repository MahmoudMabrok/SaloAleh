package tools.mo3ta.salo.ui.settings

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class SettingsBackNavigationTest {

  private fun pressSystemBack(activity: ComponentActivity?) {
    activity?.onBackPressedDispatcher?.onBackPressed()
  }

  @Test
  fun hubShowsFeaturedAppsTitleOnly() = runAndroidComposeUiTest<ComponentActivity> {
    setContent { settingsRoot() }
    waitForIdle()
    onNodeWithTag("settings_hub_grid").assertExists()
    onNodeWithText("تطبيقات مميزة").assertExists()
    onNodeWithText("تطبيقات ننصح بتجربتها").assertDoesNotExist()
  }

  @Test
  fun systemBackFromFeaturedDetailReturnsToListThenHub() = runAndroidComposeUiTest<ComponentActivity> {
    setContent { settingsRoot() }
    onNodeWithTag("settings_hub_featured_apps").performClick()
    waitForIdle()
    onNodeWithTag("featured_apps_screen").assertExists()
    onNodeWithTag("featured_app_card_0").performClick()
    waitForIdle()
    onNodeWithTag("featured_app_detail_screen").assertExists()

    pressSystemBack(activity)
    waitForIdle()
    onNodeWithTag("featured_apps_screen").assertExists()

    pressSystemBack(activity)
    waitForIdle()
    onNodeWithTag("settings_hub").assertExists()
  }

  @Test
  fun systemBackFromEachCategorySubpageReturnsToHub() = runAndroidComposeUiTest<ComponentActivity> {
    setContent { settingsRoot() }
    val rows = listOf(
      "الحساب" to "settings_subpage_back",
      "المزامنة" to "settings_subpage_back",
      "شارك الأجر" to "settings_subpage_back",
      "عن التطبيق" to "settings_subpage_back",
      "تطبيقات مميزة" to "featured_apps_back",
    )
    for ((title, backTag) in rows) {
      onNodeWithText(title).performClick()
      waitForIdle()
      pressSystemBack(activity)
      waitForIdle()
      onNodeWithTag("settings_hub").assertExists()
      // In-app arrow matches system back on list/category level.
      onNodeWithText(title).performClick()
      waitForIdle()
      onNodeWithTag(backTag).performClick()
      waitForIdle()
      onNodeWithTag("settings_hub").assertExists()
    }
  }
}

@Composable
private fun settingsRoot() {
  KoinContext {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Box(Modifier.fillMaxSize()) {
        SettingsScreen(onBack = {}, showBackButton = false)
      }
    }
  }
}
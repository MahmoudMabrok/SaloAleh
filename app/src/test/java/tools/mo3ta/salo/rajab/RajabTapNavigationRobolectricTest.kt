package tools.mo3ta.salo.rajab

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.navigation.RajabRelatedFullscreenRoute
import tools.mo3ta.salo.navigation.RajabRelatedOverlayFlags
import tools.mo3ta.salo.navigation.resolveRajabRelatedFullscreenRoute
import tools.mo3ta.salo.ui.rajab.RajabDetailTags

/**
 * Mirrors Rajab / Ramadan-prep / challenge overlay branches in [tools.mo3ta.salo.App].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1200dp-xhdpi")
@OptIn(ExperimentalTestApi::class)
class RajabTapNavigationRobolectricTest {

    @Test
    fun tapWirdFromPrep_opensRajabDetailImmediately() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme { RajabOverlayHarness() }
            }
        }
        waitForIdle()
        onNodeWithTag("ramadan_prep_screen").assertIsDisplayed()
        onNodeWithTag("rajab_works_open_khatma").performClick()
        waitForIdle()
        onNodeWithTag(RajabDetailTags.KHATMA_SCREEN).assertIsDisplayed()
        onNodeWithTag("ramadan_prep_screen").assertDoesNotExist()
    }

    @Test
    fun tapOpenChallengeFromKhatma_showsQuranChallengeWithoutBackFirst() =
        runAndroidComposeUiTest<ComponentActivity> {
            setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme { RajabOverlayHarness() }
            }
        }
            waitForIdle()
            onNodeWithTag("rajab_works_open_khatma").performClick()
            waitForIdle()
            onNodeWithTag(RajabDetailTags.OPEN_CHALLENGE).performClick()
            waitForIdle()
            onNodeWithTag("current_overlay_route").assertIsDisplayed()
            onNodeWithTag("current_overlay_route").assertTextEquals(RajabRelatedFullscreenRoute.QuranChallenge.name)
            onNodeWithTag("ramadan_prep_screen").assertDoesNotExist()
            onNodeWithTag(RajabDetailTags.KHATMA_SCREEN).assertDoesNotExist()
        }

    @Test
    fun tapContinueMushafFromAlBaqara_showsAlBaqaraChallengeWithoutBackFirst() =
        runAndroidComposeUiTest<ComponentActivity> {
            setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme { RajabOverlayHarness() }
            }
        }
            waitForIdle()
            onNodeWithTag("rajab_works_open_albaqara").performClick()
            waitForIdle()
            onNodeWithTag(RajabDetailTags.CONTINUE_MUSHAF).performClick()
            waitForIdle()
            onNodeWithTag("current_overlay_route").assertTextEquals(
                RajabRelatedFullscreenRoute.AlBaqaraChallenge.name,
            )
            onNodeWithTag("ramadan_prep_screen").assertDoesNotExist()
        }

    @Test
    fun backFromRajabDetail_returnsToRamadanPrep() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme { RajabOverlayHarness() }
            }
        }
        waitForIdle()
        onNodeWithTag("rajab_works_open_khatma").performClick()
        waitForIdle()
        onNodeWithTag("rajab_detail_back").performClick()
        waitForIdle()
        onNodeWithTag("ramadan_prep_screen").assertIsDisplayed()
        onNodeWithTag(RajabDetailTags.KHATMA_SCREEN).assertDoesNotExist()
    }

    @Test
    fun backFromQuranAfterRajabPath_returnsToMainTabs() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme { RajabOverlayHarness() }
            }
        }
        waitForIdle()
        onNodeWithTag("rajab_works_open_khatma").performClick()
        waitForIdle()
        onNodeWithTag(RajabDetailTags.OPEN_CHALLENGE).performClick()
        waitForIdle()
        onNodeWithTag("quran_challenge_back").assertIsDisplayed().performClick()
        waitForIdle()
        onNodeWithTag("current_overlay_route").assertTextEquals(RajabRelatedFullscreenRoute.MainTabs.name)
        onNodeWithTag("quran_challenge_stub").assertDoesNotExist()
    }

    @Composable
    private fun RajabOverlayHarness() {
        var flags by remember {
            mutableStateOf(
                RajabRelatedOverlayFlags(showRamadanPrep = true),
            )
        }
        val route = resolveRajabRelatedFullscreenRoute(flags)
        Column(Modifier.fillMaxSize()) {
            Text(
                text = route.name,
                modifier = Modifier.testTag("current_overlay_route"),
            )
            when (route) {
            RajabRelatedFullscreenRoute.RajabKhatmaDetail -> RajabKhatmaDetailStub(
                onBack = { flags = flags.copy(showRajabKhatmaDetail = false) },
                onOpenChallenge = {
                    flags = flags.copy(
                        showRajabKhatmaDetail = false,
                        showRamadanPrep = false,
                        showQuranChallenge = true,
                    )
                },
                onContinueMushaf = {
                    flags = flags.copy(
                        showRajabKhatmaDetail = false,
                        showRamadanPrep = false,
                        showQuranChallenge = true,
                    )
                },
            )
            RajabRelatedFullscreenRoute.RajabAlBaqaraDetail -> RajabAlBaqaraDetailStub(
                onBack = { flags = flags.copy(showRajabAlBaqaraDetail = false) },
                onOpenChallenge = {
                    flags = flags.copy(
                        showRajabAlBaqaraDetail = false,
                        showRamadanPrep = false,
                        showAlBaqaraChallenge = true,
                    )
                },
                onContinueMushaf = {
                    flags = flags.copy(
                        showRajabAlBaqaraDetail = false,
                        showRamadanPrep = false,
                        showAlBaqaraChallenge = true,
                    )
                },
            )
            RajabRelatedFullscreenRoute.RamadanPrep -> RamadanPrepStub(
                onOpenKhatma = { flags = flags.copy(showRajabKhatmaDetail = true) },
                onOpenAlBaqara = { flags = flags.copy(showRajabAlBaqaraDetail = true) },
            )
            RajabRelatedFullscreenRoute.QuranChallenge -> StubScreen(
                testTag = "quran_challenge_stub",
                backTag = "quran_challenge_back",
                onBack = {
                    flags = flags.copy(showQuranChallenge = false)
                },
            )
            RajabRelatedFullscreenRoute.AlBaqaraChallenge -> StubScreen(
                testTag = "al_baqara_challenge_stub",
                backTag = "al_baqara_challenge_back",
                onBack = {
                    flags = flags.copy(showAlBaqaraChallenge = false)
                },
            )
            else -> Box(
                Modifier
                    .fillMaxSize()
                    .testTag("main_tabs_stub"),
            )
            }
        }
    }

    @Composable
    private fun RamadanPrepStub(
        onOpenKhatma: () -> Unit,
        onOpenAlBaqara: () -> Unit,
    ) {
        Column(Modifier.fillMaxSize().testTag("ramadan_prep_screen")) {
            Button(onOpenKhatma, modifier = Modifier.testTag("rajab_works_open_khatma")) {
                Text("khatma")
            }
            Button(
                onOpenAlBaqara,
                modifier = Modifier.testTag("rajab_works_open_albaqara"),
            ) {
                Text("albaqara")
            }
        }
    }

    @Composable
    private fun RajabKhatmaDetailStub(
        onBack: () -> Unit,
        onOpenChallenge: () -> Unit,
        onContinueMushaf: () -> Unit,
    ) {
        Column(Modifier.fillMaxSize().testTag(RajabDetailTags.KHATMA_SCREEN)) {
            Button(onBack, modifier = Modifier.testTag("rajab_detail_back")) { Text("back") }
            Button(onOpenChallenge, modifier = Modifier.testTag(RajabDetailTags.OPEN_CHALLENGE)) {
                Text("challenge")
            }
            Button(onContinueMushaf, modifier = Modifier.testTag(RajabDetailTags.CONTINUE_MUSHAF)) {
                Text("mushaf")
            }
        }
    }

    @Composable
    private fun RajabAlBaqaraDetailStub(
        onBack: () -> Unit,
        onOpenChallenge: () -> Unit,
        onContinueMushaf: () -> Unit,
    ) {
        Column(Modifier.fillMaxSize().testTag(RajabDetailTags.ALBAQARA_SCREEN)) {
            Button(onBack, modifier = Modifier.testTag("rajab_detail_back")) { Text("back") }
            Button(onOpenChallenge, modifier = Modifier.testTag(RajabDetailTags.OPEN_CHALLENGE)) {
                Text("challenge")
            }
            Button(onContinueMushaf, modifier = Modifier.testTag(RajabDetailTags.CONTINUE_MUSHAF)) {
                Text("mushaf")
            }
        }
    }

    @Composable
    private fun StubScreen(testTag: String, backTag: String, onBack: () -> Unit) {
        Column(Modifier.fillMaxSize().testTag(testTag)) {
            Button(onBack, modifier = Modifier.testTag(backTag)) { Text("back") }
        }
    }
}
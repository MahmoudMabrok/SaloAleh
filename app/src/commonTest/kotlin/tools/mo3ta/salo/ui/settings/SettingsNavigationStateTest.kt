package tools.mo3ta.salo.ui.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SettingsNavigationStateTest {

    @Test
    fun popOneLevel_dismissesSheetBeforeFeaturedDetailBeforeSubpage() {
        val nav = SettingsNavigationState(
            initialSubpage = SettingsSubpage.FeaturedApps,
            initialFeaturedAppId = "tools.mo3ta.wasel",
        )
        nav.salawatVariantSheetOpen = true

        assertTrue(nav.popOneLevel())
        assertFalse(nav.salawatVariantSheetOpen)
        assertEquals("tools.mo3ta.wasel", nav.featuredAppId)

        assertTrue(nav.popOneLevel())
        assertNull(nav.featuredAppId)
        assertEquals(SettingsSubpage.FeaturedApps, nav.subpage)

        assertTrue(nav.popOneLevel())
        assertNull(nav.subpage)

        assertFalse(nav.popOneLevel())
    }

    @Test
    fun saver_mapsLegacyShareAndSupportToAbout() {
        val fromShare = SettingsNavigationState.Saver.restore(listOf("Share", null, false))
        val fromSupport = SettingsNavigationState.Saver.restore(listOf("Support", null, false))
        assertEquals(SettingsSubpage.About, fromShare?.subpage)
        assertEquals(SettingsSubpage.About, fromSupport?.subpage)
    }

    @Test
    fun consumesSystemBack_whenAnyLayerOpen() {
        val nav = SettingsNavigationState()
        assertFalse(nav.consumesSystemBack)

        nav.subpage = SettingsSubpage.MyAccount
        assertTrue(nav.consumesSystemBack)

        nav.featuredAppId = "x"
        assertTrue(nav.consumesSystemBack)

        nav.salawatVariantSheetOpen = true
        assertTrue(nav.consumesSystemBack)
    }
}
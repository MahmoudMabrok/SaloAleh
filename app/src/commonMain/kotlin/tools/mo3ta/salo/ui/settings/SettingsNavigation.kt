package tools.mo3ta.salo.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import tools.mo3ta.salo.ui.PlatformBackHandler

/**
 * In-tab Settings navigation. System back pops one level at a time before the App tab
 * handler runs: salawat sheet → featured app detail → category sub-page → hub.
 */
@Stable
internal class SettingsNavigationState(
    initialSubpage: SettingsSubpage? = null,
    initialFeaturedAppId: String? = null,
) {
    var subpage: SettingsSubpage? by mutableStateOf(initialSubpage)
    var featuredAppId: String? by mutableStateOf(initialFeaturedAppId)
    var salawatVariantSheetOpen: Boolean by mutableStateOf(false)

    val consumesSystemBack: Boolean
        get() = salawatVariantSheetOpen || featuredAppId != null || subpage != null

    fun popOneLevel(): Boolean {
        when {
            salawatVariantSheetOpen -> {
                salawatVariantSheetOpen = false
                return true
            }
            featuredAppId != null -> {
                featuredAppId = null
                return true
            }
            subpage != null -> {
                subpage = null
                return true
            }
            else -> return false
        }
    }

    companion object {
        val Saver: Saver<SettingsNavigationState, List<Any?>> = Saver(
            save = { state ->
                listOf(
                    state.subpage?.name,
                    state.featuredAppId,
                    state.salawatVariantSheetOpen,
                )
            },
            restore = { saved ->
                val subpageName = saved[0] as String?
                val subpage = subpageName?.let { name ->
                    when (name) {
                        "Nickname", "Account", "Sync" -> SettingsSubpage.MyAccount
                        "Share", "Support" -> SettingsSubpage.About
                        else -> SettingsSubpage.entries.firstOrNull { it.name == name }
                    }
                }
                SettingsNavigationState(
                    initialSubpage = subpage,
                    initialFeaturedAppId = saved[1] as String?,
                ).also { restored ->
                    restored.salawatVariantSheetOpen = saved[2] as Boolean
                }
            },
        )
    }
}

@Composable
internal fun rememberSettingsNavigation(): SettingsNavigationState =
    rememberSaveable(saver = SettingsNavigationState.Saver) {
        SettingsNavigationState()
    }

@Composable
internal fun SettingsSystemBackHandler(navigation: SettingsNavigationState) {
    PlatformBackHandler(enabled = navigation.consumesSystemBack) {
        navigation.popOneLevel()
    }
}

package tools.mo3ta.salo.data.league

import com.russhwolf.settings.Settings

enum class LeagueMembersLayout {
    LIST,
    GRID,
}

class LeagueLayoutStore(private val settings: Settings) {
    var layout: LeagueMembersLayout
        get() = when (settings.getString(KEY_LAYOUT, LeagueMembersLayout.LIST.name)) {
            LeagueMembersLayout.GRID.name -> LeagueMembersLayout.GRID
            else -> LeagueMembersLayout.LIST
        }
        set(value) = settings.putString(KEY_LAYOUT, value.name)

    private companion object {
        const val KEY_LAYOUT = "league_members_layout"
    }
}
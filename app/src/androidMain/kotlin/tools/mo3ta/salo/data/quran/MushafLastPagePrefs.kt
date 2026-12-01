package tools.mo3ta.salo.data.quran

import android.content.Context

/** Same file the reader writes, so "continue" and the khatma seed see one last page. */
internal object MushafLastPagePrefs {
    const val FILE = "mushaf_text_reader"
    const val KEY_LAST_PAGE = "last_page"

    fun lastPage(context: Context): Int? {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_LAST_PAGE)) return null
        return prefs.getInt(KEY_LAST_PAGE, 1).takeIf { it in 1..604 }
    }

    fun setLastPage(context: Context, page: Int) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_LAST_PAGE, page)
            .apply()
    }
}

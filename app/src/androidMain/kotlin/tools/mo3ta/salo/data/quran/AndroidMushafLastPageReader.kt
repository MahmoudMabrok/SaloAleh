package tools.mo3ta.salo.data.quran

import android.content.Context

class AndroidMushafLastPageReader(private val context: Context) : MushafLastPageReader {
    override fun lastOpenedPage(): Int? = MushafLastPagePrefs.lastPage(context)
}

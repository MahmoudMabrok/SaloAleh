package tools.mo3ta.salo

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import tools.mo3ta.salo.di.androidModule
import tools.mo3ta.salo.di.appModule

class TestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidAppContext.init(this)
        if (GlobalContext.getOrNull() == null) {
            startKoin {
                androidContext(this@TestApplication)
                modules(appModule, androidModule)
            }
        }
        val clazz = Class.forName("org.jetbrains.compose.resources.AndroidContextProvider")
        val companion = clazz.getDeclaredField("Companion").get(null)
        val setter = companion.javaClass.getDeclaredMethod("setANDROID_CONTEXT", android.content.Context::class.java)
        setter.isAccessible = true
        setter.invoke(companion, this)
    }
}

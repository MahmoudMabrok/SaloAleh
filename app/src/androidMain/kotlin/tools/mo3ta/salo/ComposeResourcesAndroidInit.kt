package tools.mo3ta.salo

import android.content.Context

/** Required for `stringResource` in secondary processes that skip full [SaloApplication] startup. */
fun initComposeResourcesAndroidContext(context: Context) {
    runCatching {
        val clazz = Class.forName("org.jetbrains.compose.resources.AndroidContextProvider")
        val companion = clazz.getDeclaredField("Companion").get(null)
        val setter = companion.javaClass.getDeclaredMethod("setANDROID_CONTEXT", Context::class.java)
        setter.isAccessible = true
        setter.invoke(companion, context)
    }
}
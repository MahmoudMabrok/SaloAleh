package tools.mo3ta.salo.featuredapps

import org.jetbrains.compose.resources.ExperimentalResourceApi
import tools.mo3ta.salo.generated.resources.Res

@OptIn(ExperimentalResourceApi::class)
actual suspend fun readFeaturedAppsBundledJson(): String =
    Res.readBytes("files/featured_apps_default.json").decodeToString()
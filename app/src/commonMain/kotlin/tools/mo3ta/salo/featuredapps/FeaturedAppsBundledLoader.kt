package tools.mo3ta.salo.featuredapps

import kotlinx.coroutines.runBlocking

/** Parsed once at DI startup so the Featured Apps screen can render immediately. */
class FeaturedAppsBundledLoader {
    val apps: List<FeaturedApp> = runBlocking {
        runCatching {
            parseFeaturedAppsManifest(readFeaturedAppsBundledJson()).apps
        }.getOrDefault(emptyList())
    }
}
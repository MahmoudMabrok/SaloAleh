package tools.mo3ta.salo.featuredapps

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class FeaturedAppsManifestDto(
    val version: Int = 0,
    val updatedAt: String = "",
    val apps: List<FeaturedAppDto> = emptyList(),
)

@Serializable
data class FeaturedAppDto(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconUrl: String? = null,
    val playUrl: String = "",
    val order: Int = 0,
)

data class FeaturedApp(
    val id: String,
    val name: String,
    val description: String,
    val iconUrl: String?,
    val playUrl: String,
    val order: Int,
)

data class FeaturedAppsManifest(
    val version: Int,
    val updatedAt: String,
    val apps: List<FeaturedApp>,
)

enum class FeaturedAppsContentSource {
    REMOTE,
    CACHE,
    BUNDLED,
}

data class FeaturedAppsLoadResult(
    val manifest: FeaturedAppsManifest?,
    val source: FeaturedAppsContentSource,
    val usedStaleCacheOnFailure: Boolean = false,
)

val FEATURED_APPS_JSON = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

fun parseFeaturedAppsManifest(json: String): FeaturedAppsManifest {
    val dto = FEATURED_APPS_JSON.decodeFromString<FeaturedAppsManifestDto>(json)
    return dto.toDomain()
}

private fun FeaturedAppsManifestDto.toDomain(): FeaturedAppsManifest {
    val builtApps = apps
        .filter { it.id.isNotBlank() && it.id != FeaturedAppsConfig.SALO_PACKAGE_ID }
        .map { it.toDomain() }
        .sortedBy { it.order }
    return FeaturedAppsManifest(
        version = version,
        updatedAt = updatedAt,
        apps = builtApps,
    )
}

private fun FeaturedAppDto.toDomain(): FeaturedApp {
    val pkg = id.trim()
    val url = playUrl.trim().ifBlank {
        "https://play.google.com/store/apps/details?id=$pkg"
    }
    return FeaturedApp(
        id = pkg,
        name = name.ifBlank { pkg.substringAfterLast('.') },
        description = description.trim(),
        iconUrl = iconUrl?.trim()?.takeIf { it.startsWith("http") },
        playUrl = url,
        order = order,
    )
}
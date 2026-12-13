package tools.mo3ta.salo.ui

import java.io.File

/**
 * Robolectric captures land under [docs/screenshots/pr-&lt;n&gt;/] locally, then copy to the
 * shared `pr-media` branch as `pr-&lt;n&gt;/` for raw.githubusercontent.com links.
 */
object PrMediaScreenshotPaths {
    fun outputDir(prNumber: String = System.getenv("PR_MEDIA_PR")?.trim().orEmpty().ifEmpty { "local" }): File {
        val repoRoot = File(System.getProperty("user.dir")!!).let { if (it.name == "app") it.parentFile!! else it }
        return File(repoRoot, "docs/screenshots/pr-$prNumber").apply { mkdirs() }
    }
}
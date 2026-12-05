package tools.mo3ta.salo.featuredapps

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FeaturedAppsModelsTest {

    @Test
    fun parseManifest_filtersSaloAndSortsByOrder() {
        val json = """
            {
              "version": 1,
              "apps": [
                {"id": "tools.mo3ta.salo", "name": "Salo", "playUrl": "https://example.com/salo", "order": 0},
                {"id": "b.app", "name": "B", "playUrl": "https://example.com/b", "order": 2},
                {"id": "a.app", "name": "A", "playUrl": "https://example.com/a", "order": 1}
              ]
            }
        """.trimIndent()
        val manifest = parseFeaturedAppsManifest(json)
        assertEquals(2, manifest.apps.size)
        assertEquals("a.app", manifest.apps[0].id)
        assertEquals("b.app", manifest.apps[1].id)
        assertTrue(manifest.apps.none { it.id == FeaturedAppsConfig.SALO_PACKAGE_ID })
    }
}
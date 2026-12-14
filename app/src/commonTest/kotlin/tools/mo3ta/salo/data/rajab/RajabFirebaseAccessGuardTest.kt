package tools.mo3ta.salo.data.rajab

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Rajab/Shaʿbān must talk to Firebase only to **write** a completion (`setValue` on
 * `rajab/completions/...`). No RTDB reads or listeners; community counts come from
 * [RAJAB_LATEST_URL] and per-user state from local settings.
 */
class RajabFirebaseAccessGuardTest {

    @Test
    fun rajabPackages_useFirebaseOnlyForCompletionWrites() {
        val repoRoot = locateRepoRoot()
        val relPaths = rajabFeatureKotlinFiles(repoRoot)
        assertTrue(relPaths.isNotEmpty(), "expected Rajab feature sources under ${repoRoot.absolutePath}")

        val firebaseClientName = "RajabCompletionsFirebaseClient.kt"
        val forbiddenFirebaseImports = listOf(
            "dev.gitlive.firebase",
            "Firebase.database",
            "firebase.database",
        )
        val forbiddenReadPatterns = listOf(
            "getValue",
            "valueEvents",
            "childEvents",
            "addValueEventListener",
            "observeChild",
            "updateChildren",
            "removeValue",
        )

        for (rel in relPaths) {
            val text = repoRoot.resolve(rel).readText()
            val isFirebaseWriter = rel.endsWith(firebaseClientName)
            if (!isFirebaseWriter) {
                forbiddenFirebaseImports.forEach { needle ->
                    assertTrue(
                        needle !in text,
                        "$rel must not import or use Firebase ($needle)",
                    )
                }
                continue
            }
            assertTrue(
                "setValue" in text,
                "$rel must write completions via setValue",
            )
            forbiddenReadPatterns.forEach { needle ->
                if (needle in text) {
                    fail("$rel must not perform Firebase reads/listeners (found `$needle`)")
                }
            }
        }

        assertTrue(
            RAJAB_LATEST_URL.startsWith("https://mo3ta.top/"),
            "community counts must load from mo3ta.top published JSON, not RTDB",
        )
        assertTrue(
            "firebase" !in RAJAB_LATEST_URL.lowercase(),
            "community JSON URL must not be a Firebase endpoint",
        )
    }

    private fun locateRepoRoot(): java.io.File {
        var dir = java.io.File(System.getProperty("user.dir")!!)
        if (dir.name == "app") dir = dir.parentFile!!
        return dir
    }

    private fun rajabFeatureKotlinFiles(repoRoot: java.io.File): List<String> {
        val roots = listOf(
            "app/src/commonMain/kotlin/tools/mo3ta/salo/data/rajab",
            "app/src/commonMain/kotlin/tools/mo3ta/salo/domain/rajab",
            "app/src/commonMain/kotlin/tools/mo3ta/salo/ui/rajab",
            "app/src/commonMain/kotlin/tools/mo3ta/salo/rajab",
        )
        val files = mutableListOf<String>()
        for (root in roots) {
            val base = repoRoot.resolve(root)
            if (!base.isDirectory) continue
            base.walkTopDown()
                .filter { it.isFile && it.extension == "kt" }
                .forEach { files += it.relativeTo(repoRoot).path.replace('\\', '/') }
        }
        listOf(
            "app/src/commonMain/kotlin/tools/mo3ta/salo/presentation/RajabPrepViewModel.kt",
            "app/src/commonMain/kotlin/tools/mo3ta/salo/presentation/RajabAdhkarViewModel.kt",
        ).forEach { rel ->
            if (repoRoot.resolve(rel).isFile) files += rel
        }
        return files.distinct().sorted()
    }
}
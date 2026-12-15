package org.pontedesinais.content

import java.io.File

/**
 * Finds the canonical content files (/content/cards.json and card.schema.json).
 *
 * Unit tests run from the app module directory, so we walk up until we find the
 * repository's content folder. Tests read the ONE source of truth, the same file the
 * build copies into assets — so a broken card file fails the build (T002, FR-1).
 */
object TestContent {
    private fun repoRoot(): File {
        var dir: File? = File(System.getProperty("user.dir") ?: ".")
        while (dir != null) {
            if (File(dir, "content/card.schema.json").exists()) return dir
            dir = dir.parentFile
        }
        error("Could not find the /content folder from ${System.getProperty("user.dir")}")
    }

    val cardsFile: File get() = File(repoRoot(), "content/cards.json")
    val schemaFile: File get() = File(repoRoot(), "content/card.schema.json")
    val videosDir: File get() = File(repoRoot(), "content/videos")
}

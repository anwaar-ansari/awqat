package com.adhkar.tools.importer

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Seed schema mirror of the app's
 * app/src/main/java/com/adhkar/app/core/db/seed/SeedModels.kt — keep the two
 * in sync (checked manually; a shared module comes later if it pays off).
 */
@Serializable
data class SeedFile(
    val schemaVersion: Int,
    val source: SeedSource,
    val entries: List<SeedEntry>,
)

@Serializable
data class SeedSource(
    val id: String,
    val version: String,
    val contentHash: String? = null,
)

@Serializable
data class SeedEntry(
    val id: String,
    val window: String,
    val category: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val repeatCount: Int = 1,
    val virtueNote: String = "",
    val source: String = "",
    val grading: String = "",
    val audioPath: String? = null,
    val verified: Boolean = false,
    val essential: Boolean = false,
    val variant: String = "",
    val sortOrder: Int = 0,
)

object SeedJson {
    val json: Json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        prettyPrintIndent = "  "
        // Write every field explicitly (verified=false, grading="", ...) so the
        // seed is self-describing for human review.
        encodeDefaults = true
    }
}

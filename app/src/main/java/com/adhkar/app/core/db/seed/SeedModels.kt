package com.adhkar.app.core.db.seed

import com.adhkar.app.core.db.AdhkarEntryEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Seed file schema (also documented in tools/seed_schema.md).
 *
 * The bundled seed initially contains obvious placeholders with
 * verified = false. Real content arrives only through an approved
 * OpenDua import (tools-importer) or a user-supplied seed file.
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
    /** Optional word-by-word glosses supplied by an approved seed. */
    val wordMeanings: Map<String, String> = emptyMap(),
    val sortOrder: Int = 0,
)

fun SeedEntry.toEntity(): AdhkarEntryEntity = AdhkarEntryEntity(
    id = id,
    window = window,
    category = category,
    arabic = arabic,
    transliteration = transliteration,
    translation = translation,
    repeatCount = repeatCount,
    virtueNote = virtueNote,
    source = source,
    grading = grading,
    audioPath = audioPath,
    verified = verified,
    sortOrder = sortOrder,
    essential = essential,
    variant = variant,
    wordMeanings = if (wordMeanings.isEmpty()) "" else SeedParser.json.encodeToString(wordMeanings),
)

object SeedParser {
    val json: Json = Json { ignoreUnknownKeys = true }

    fun parse(text: String): SeedFile =
        json.decodeFromString(SeedFile.serializer(), text)

    fun render(file: SeedFile): String =
        json.encodeToString(SeedFile.serializer(), file)
}
